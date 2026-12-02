import {
  escapeForComment,
  isValidPackageName,
  sanitizePackageName,
  singularize,
  toClassName,
  toFieldName,
  toPascalCase,
  uniqueName,
} from "./naming";
import type {
  ConversionResult,
  Diagnostic,
  JsonToJavaOptions,
} from "./types";

type JsonObject = Record<string, unknown>;

type TypeKind = "string" | "number" | "boolean" | "object" | "array" | "any";

interface TypeModel {
  kind: TypeKind;
  className?: string;
  element?: TypeModel;
  nullable?: boolean;
}

interface FieldModel {
  jsonName: string;
  name: string;
  type: TypeModel;
}

interface ClassModel {
  name: string;
  fields: FieldModel[];
}

interface BuildContext {
  classes: ClassModel[];
  classNames: Set<string>;
  diagnostics: Diagnostic[];
  options: JsonToJavaOptions;
}

function isPlainObject(value: unknown): value is JsonObject {
  return typeof value === "object" && value !== null && !Array.isArray(value);
}

function classify(value: unknown): TypeKind {
  if (Array.isArray(value)) return "array";
  if (isPlainObject(value)) return "object";
  if (typeof value === "string") return "string";
  if (typeof value === "number") return "number";
  if (typeof value === "boolean") return "boolean";
  return "any";
}

function buildClassFromObjects(
  objects: JsonObject[],
  hint: string,
  ctx: BuildContext,
  path: string,
): string {
  const base = toClassName(singularize(hint) || "Item", "Item");
  const name = uniqueName(base, ctx.classNames);
  const model: ClassModel = { name, fields: [] };
  ctx.classes.push(model);
  fillClassFromObjects(model, objects, ctx, path);
  return name;
}

function fillClassFromObjects(
  model: ClassModel,
  objects: JsonObject[],
  ctx: BuildContext,
  path: string,
): void {
  const keys = new Set<string>();
  for (const object of objects) {
    for (const key of Object.keys(object)) keys.add(key);
  }

  const usedFieldNames = new Set<string>();
  let renamed = 0;

  for (const jsonKey of keys) {
    const values = objects
      .filter((object) => Object.prototype.hasOwnProperty.call(object, jsonKey))
      .map((object) => object[jsonKey]);

    const type = inferFromValues(
      values,
      jsonKey,
      ctx,
      `${path}.${jsonKey}`,
    );
    const fieldName = uniqueName(toFieldName(jsonKey), usedFieldNames);

    if (fieldName !== jsonKey) renamed += 1;

    model.fields.push({
      jsonName: jsonKey,
      name: fieldName,
      type,
    });
  }

  if (renamed > 0) {
    ctx.diagnostics.push({
      level: "warning",
      message: `Class ${model.name}: ${renamed} JSON key${
        renamed === 1 ? " was" : "s were"
      } renamed to valid Java identifiers. Mapping comments are included in the generated source.`,
    });
  }
}

function inferFromValues(
  values: unknown[],
  hint: string,
  ctx: BuildContext,
  path: string,
): TypeModel {
  const nonNull = values.filter((value) => value !== null);
  const nullable = nonNull.length !== values.length;

  if (nonNull.length === 0) {
    ctx.diagnostics.push({
      level: "warning",
      message: `Only null values were found for ${path}; the field will use Object.`,
    });
    return { kind: "any", nullable: true };
  }

  const categories = new Set(nonNull.map(classify));
  if (categories.size > 1) {
    ctx.diagnostics.push({
      level: "warning",
      message: `Mixed value types were found for ${path}; the field will use Object.`,
    });
    return { kind: "any", nullable: true };
  }

  const kind = categories.values().next().value as TypeKind;

  switch (kind) {
    case "string":
      return { kind: "string", nullable };
    case "number":
      return { kind: "number", nullable };
    case "boolean":
      return { kind: "boolean", nullable };
    case "object": {
      const className = buildClassFromObjects(
        nonNull.filter(isPlainObject),
        hint,
        ctx,
        path,
      );
      return { kind: "object", className, nullable };
    }
    case "array": {
      const items = nonNull.filter(Array.isArray).flatMap((value) => value);
      const element = inferFromValues(
        items,
        singularize(hint) || "Item",
        ctx,
        `${path}[]`,
      );
      return { kind: "array", element, nullable };
    }
    default:
      ctx.diagnostics.push({
        level: "warning",
        message: `Unsupported value type at ${path}; the field will use Object.`,
      });
      return { kind: "any", nullable: true };
  }
}

function renderType(
  type: TypeModel,
  options: JsonToJavaOptions,
  imports: Set<string>,
): string {
  switch (type.kind) {
    case "string":
      return "String";
    case "number":
      if (options.numberType === "BigDecimal") {
        imports.add("java.math.BigDecimal");
        return "BigDecimal";
      }
      return "double";
    case "boolean":
      return type.nullable ? "Boolean" : "boolean";
    case "object":
      return type.className ?? "Object";
    case "array": {
      const element = renderType(
        type.element ?? { kind: "any" },
        options,
        imports,
      );
      if (options.collectionType === "list") {
        imports.add("java.util.List");
        return `List<${element}>`;
      }
      return `${element}[]`;
    }
    default:
      return "Object";
  }
}

function accessorSuffix(fieldName: string): string {
  return `${toPascalCase(fieldName)}${fieldName.endsWith("_") ? "_" : ""}`;
}

function renderFieldComment(field: FieldModel, pad: string): string[] {
  if (field.name === field.jsonName) return [];
  return [
    `${pad}// JSON key: ${JSON.stringify(escapeForComment(field.jsonName))}`,
  ];
}

function renderRecord(
  model: ClassModel,
  options: JsonToJavaOptions,
  imports: Set<string>,
  level: number,
  isRoot: boolean,
  nestedClasses: ClassModel[],
): string {
  const pad = " ".repeat(options.indent * level);
  const memberPad = " ".repeat(options.indent * (level + 1));
  const lines: string[] = [];

  if (isRoot) {
    lines.push(`${pad}/**`);
    lines.push(`${pad} * Generated from JSON by MiniJSON Studio.`);
    lines.push(`${pad} */`);
  }

  const renamed = model.fields.filter(
    (field) => field.name !== field.jsonName,
  );
  if (renamed.length > 0) {
    lines.push(
      `${pad}// JSON keys: ${renamed
        .map(
          (field) =>
            `${JSON.stringify(escapeForComment(field.jsonName))} -> ${field.name}`,
        )
        .join(", ")}`,
    );
  }

  if (model.fields.length === 0) {
    lines.push(`${pad}public record ${model.name}() {`);
  } else {
    lines.push(`${pad}public record ${model.name}(`);
    model.fields.forEach((field, index) => {
      const type = renderType(field.type, options, imports);
      const comma = index === model.fields.length - 1 ? "" : ",";
      lines.push(
        `${memberPad}${type} ${field.name}${comma}`,
      );
    });
    lines.push(`${pad}) {`);
  }

  for (const nestedClass of nestedClasses) {
    lines.push("");
    lines.push(
      renderRenderableClass(
        nestedClass,
        options,
        imports,
        level + 1,
        false,
        [],
      ),
    );
  }

  if (nestedClasses.length > 0) lines.push("");
  lines.push(`${pad}}`);
  return lines.join("\n");
}

function renderRenderableClass(
  model: ClassModel,
  options: JsonToJavaOptions,
  imports: Set<string>,
  level: number,
  isRoot: boolean,
  nestedClasses: ClassModel[],
): string {
  if (options.style === "record") {
    return renderRecord(
      model,
      options,
      imports,
      level,
      isRoot,
      nestedClasses,
    );
  }
  return renderClass(
    model,
    options,
    imports,
    level,
    isRoot,
    nestedClasses,
  );
}

function renderClass(
  model: ClassModel,
  options: JsonToJavaOptions,
  imports: Set<string>,
  level: number,
  isRoot: boolean,
  nestedClasses: ClassModel[],
): string {
  const pad = " ".repeat(options.indent * level);
  const memberPad = " ".repeat(options.indent * (level + 1));
  const lines: string[] = [];

  if (isRoot) {
    lines.push(`${pad}/**`);
    lines.push(`${pad} * Generated from JSON by MiniJSON Studio.`);
    lines.push(`${pad} */`);
  }

  const declaration = isRoot ? "public class" : "public static class";
  lines.push(`${pad}${declaration} ${model.name} {`);

  if (model.fields.length > 0) {
    for (const field of model.fields) {
      lines.push(...renderFieldComment(field, memberPad));
      const type = renderType(field.type, options, imports);
      const visibility = options.style === "pojo" ? "private" : "public";
      lines.push(`${memberPad}${visibility} ${type} ${field.name};`);
    }
    lines.push("");
  }

  const constructorParams = model.fields
    .map(
      (field) =>
        `${renderType(field.type, options, imports)} ${field.name}`,
    )
    .join(", ");

  lines.push(`${memberPad}public ${model.name}() {}`);

  if (model.fields.length > 0) {
    lines.push("");
    lines.push(`${memberPad}public ${model.name}(${constructorParams}) {`);
    for (const field of model.fields) {
      lines.push(
        `${memberPad}${" ".repeat(options.indent)}this.${field.name} = ${field.name};`,
      );
    }
    lines.push(`${memberPad}}`);
  }

  if (options.style === "pojo" && model.fields.length > 0) {
    for (const field of model.fields) {
      const type = renderType(field.type, options, imports);
      const suffix = accessorSuffix(field.name);
      const isPrimitiveBoolean =
        field.type.kind === "boolean" && !field.type.nullable;
      const getterPrefix = isPrimitiveBoolean ? "is" : "get";

      lines.push("");
      lines.push(`${memberPad}public ${type} ${getterPrefix}${suffix}() {`);
      lines.push(
        `${memberPad}${" ".repeat(options.indent)}return ${field.name};`,
      );
      lines.push(`${memberPad}}`);
      lines.push("");
      lines.push(
        `${memberPad}public void set${suffix}(${type} ${field.name}) {`,
      );
      lines.push(
        `${memberPad}${" ".repeat(options.indent)}this.${field.name} = ${field.name};`,
      );
      lines.push(`${memberPad}}`);
    }
  }

  for (const nestedClass of nestedClasses) {
    lines.push("");
    lines.push(
      renderRenderableClass(
        nestedClass,
        options,
        imports,
        level + 1,
        false,
        [],
      ),
    );
  }

  lines.push(`${pad}}`);
  return lines.join("\n");
}

function parseJson(input: string): {
  value?: unknown;
  diagnostic?: Diagnostic;
} {
  try {
    return { value: JSON.parse(input) };
  } catch (error) {
    const message = error instanceof Error ? error.message : String(error);
    const lineColumn = message.match(/line\s+(\d+)\s+column\s+(\d+)/i);
    const position = message.match(/position\s+(\d+)/i);

    let line: number | undefined;
    let column: number | undefined;

    if (lineColumn) {
      line = Number(lineColumn[1]);
      column = Number(lineColumn[2]);
    } else if (position) {
      const index = Number(position[1]);
      const before = input.slice(0, index);
      const lines = before.split(/\r\n|\r|\n/);
      line = lines.length;
      column = lines[lines.length - 1].length + 1;
    }

    return {
      diagnostic: {
        level: "error",
        message: message.replace(/^JSON\.parse:\s*/i, "").trim(),
        line,
        column,
      },
    };
  }
}

export function jsonToJava(
  input: string,
  options: JsonToJavaOptions,
): ConversionResult {
  const diagnostics: Diagnostic[] = [];

  if (!input.trim()) {
    diagnostics.push({
      level: "error",
      message: "Paste or upload a JSON document to generate Java classes.",
    });
    return {
      output: "",
      diagnostics,
      stats: { classes: 0, fields: 0, lines: 0, characters: 0 },
    };
  }

  const normalizedInput = input.replace(/^\uFEFF/, "");
  const parsed = parseJson(normalizedInput);
  if (parsed.diagnostic) {
    return {
      output: "",
      diagnostics: [parsed.diagnostic],
      stats: { classes: 0, fields: 0, lines: 0, characters: 0 },
    };
  }

  const root = parsed.value;
  if (!isPlainObject(root) && !Array.isArray(root)) {
    diagnostics.push({
      level: "error",
      message:
        "The root JSON value must be an object or an array. Scalars cannot be converted into a class.",
    });
    return {
      output: "",
      diagnostics,
      stats: { classes: 0, fields: 0, lines: 0, characters: 0 },
    };
  }

  const requestedName = options.className.trim();
  const rootName = toClassName(requestedName || "Root", "Root");
  if (requestedName && requestedName !== rootName) {
    diagnostics.push({
      level: "warning",
      message: `Class name "${requestedName}" was adjusted to "${rootName}" to make it a valid Java identifier.`,
    });
  }

  let packageName = options.packageName.trim();
  if (packageName && !isValidPackageName(packageName)) {
    const sanitized = sanitizePackageName(packageName);
    diagnostics.push({
      level: "warning",
      message: sanitized
        ? `Package name "${packageName}" was adjusted to "${sanitized}".`
        : `Package name "${packageName}" was removed because it was not valid.`,
    });
    packageName = sanitized;
  }

  const ctx: BuildContext = {
    classes: [],
    classNames: new Set<string>(),
    diagnostics,
    options,
  };
  const rootClass: ClassModel = {
    name: uniqueName(rootName, ctx.classNames),
    fields: [],
  };
  ctx.classes.push(rootClass);

  if (isPlainObject(root)) {
    fillClassFromObjects(rootClass, [root], ctx, rootName);
  } else {
    const elementHint = rootName.endsWith("List")
      ? rootName.slice(0, -4) || "Item"
      : `${rootName}Item`;
    const elementType = inferFromValues(
      root,
      elementHint,
      ctx,
      `${rootName}[]`,
    );
    rootClass.fields.push({
      jsonName: "items",
      name: "items",
      type: { kind: "array", element: elementType, nullable: false },
    });
  }

  const imports = new Set<string>();
  const body = renderRenderableClass(
    ctx.classes[0],
    options,
    imports,
    0,
    true,
    ctx.classes.slice(1),
  );

  const sections: string[] = [];
  if (packageName) sections.push(`package ${packageName};`);
  if (imports.size > 0) {
    sections.push(
      [...imports]
        .sort()
        .map((importName) => `import ${importName};`)
        .join("\n"),
    );
  }
  sections.push(body);

  const output = `${sections.join("\n\n")}\n`;
  const fieldCount = ctx.classes.reduce(
    (total, model) => total + model.fields.length,
    0,
  );

  if (ctx.classes.every((model) => model.fields.length === 0)) {
    diagnostics.push({
      level: "info",
      message: "The JSON object did not contain any properties.",
    });
  }

  return {
    output,
    diagnostics,
    stats: {
      classes: ctx.classes.length,
      fields: fieldCount,
      lines: output.split(/\r\n|\r|\n/).length,
      characters: output.length,
    },
  };
}
