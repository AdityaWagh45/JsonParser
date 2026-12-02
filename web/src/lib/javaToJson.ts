import { lexJava, type JavaToken } from "./javaLexer";
import type {
  ConversionResult,
  Diagnostic,
  JavaToJsonOptions,
} from "./types";

type JavaType =
  | { kind: "primitive"; name: string }
  | { kind: "named"; name: string; args: JavaType[] }
  | { kind: "array"; element: JavaType }
  | { kind: "wildcard"; bound?: JavaType }
  | { kind: "unknown"; text: string };

interface Annotation {
  name: string;
  strings: string[];
  line: number;
}

interface JavaField {
  name: string;
  jsonName?: string;
  type: JavaType;
  line: number;
}

interface JavaClass {
  name: string;
  kind: "class" | "record" | "enum" | "interface";
  fields: JavaField[];
  nested: JavaClass[];
  annotations: Annotation[];
  line: number;
  enumConstants: string[];
}

const MODIFIERS = new Set([
  "public",
  "private",
  "protected",
  "static",
  "final",
  "abstract",
  "synchronized",
  "native",
  "transient",
  "volatile",
  "strictfp",
  "default",
  "sealed",
]);

const TYPE_KEYWORDS = new Set(["class", "record", "enum", "interface"]);

const PRIMITIVES = new Set([
  "byte",
  "short",
  "int",
  "long",
  "float",
  "double",
  "boolean",
  "char",
  "void",
]);

const STRING_LIKE = new Set([
  "String",
  "CharSequence",
  "UUID",
  "URI",
  "URL",
  "LocalDate",
  "LocalDateTime",
  "LocalTime",
  "ZonedDateTime",
  "OffsetDateTime",
  "Instant",
  "Date",
  "Timestamp",
  "Duration",
  "Period",
]);

const INTEGER_LIKE = new Set([
  "Integer",
  "Long",
  "Short",
  "Byte",
  "BigInteger",
  "AtomicInteger",
  "AtomicLong",
]);

const DECIMAL_LIKE = new Set(["Double", "Float", "BigDecimal", "Number"]);

const LIST_LIKE = new Set([
  "List",
  "Set",
  "Collection",
  "Iterable",
  "ArrayList",
  "LinkedList",
  "HashSet",
  "TreeSet",
  "LinkedHashSet",
  "Queue",
  "Deque",
  "ArrayDeque",
  "Vector",
]);

const MAP_LIKE = new Set([
  "Map",
  "HashMap",
  "LinkedHashMap",
  "TreeMap",
  "ConcurrentHashMap",
  "Properties",
]);

function simpleName(name: string): string {
  const parts = name.split(".");
  return parts[parts.length - 1] || name;
}

function simpleAnnotationName(name: string): string {
  return simpleName(name);
}

class JavaParser {
  private readonly tokens: JavaToken[];
  private pos = 0;

  constructor(source: string) {
    this.tokens = lexJava(source);
  }

  parse(): JavaClass[] {
    const classes: JavaClass[] = [];

    while (!this.isEof()) {
      const start = this.pos;
      const annotations = this.parseAnnotations();
      const modifiers = this.parseModifiers();

      if (TYPE_KEYWORDS.has(this.peek().value)) {
        const declaration = this.parseTypeDeclaration(annotations, modifiers);
        if (declaration) classes.push(declaration);
      } else {
        this.advance();
      }

      if (this.pos === start) this.advance();
    }

    return classes;
  }

  private parseTypeDeclaration(
    annotations: Annotation[],
    _modifiers: string[],
  ): JavaClass | null {
    const keyword = this.advance();
    const kind = keyword.value as JavaClass["kind"];
    const nameToken = this.peek();
    if (nameToken.kind !== "identifier") {
      this.recoverDeclaration();
      return null;
    }
    this.advance();

    const model: JavaClass = {
      name: nameToken.value,
      kind,
      fields: [],
      nested: [],
      annotations,
      line: nameToken.line,
      enumConstants: [],
    };

    if (kind === "record") {
      if (this.peek().value === "<") this.skipBalancedAngle();
      if (this.peek().value === "(") this.parseRecordComponents(model);
    } else if (this.peek().value === "<") {
      this.skipBalancedAngle();
    }

    this.skipUntilOpenBrace();
    if (!this.match("{")) return model;

    if (kind === "enum") {
      this.parseEnumBody(model);
    } else {
      this.parseClassBody(model);
    }

    return model;
  }

  private parseRecordComponents(model: JavaClass): void {
    if (!this.match("(")) return;

    while (!this.isEof() && this.peek().value !== ")") {
      const annotations = this.parseAnnotations();
      this.parseModifiers();
      const type = this.parseType();
      if (!type) {
        this.advance();
        continue;
      }

      const nameToken = this.peek();
      if (nameToken.kind !== "identifier") {
        this.advance();
        continue;
      }
      this.advance();

      this.addField(
        model,
        nameToken.value,
        type,
        annotations,
        [],
        nameToken.line,
      );

      if (!this.match(",")) break;
    }

    this.match(")");
  }

  private parseEnumBody(model: JavaClass): void {
    while (!this.isEof() && this.peek().value !== "}") {
      this.parseAnnotations();
      if (this.match(";")) break;

      if (this.peek().kind === "identifier") {
        const constant = this.advance().value;
        model.enumConstants.push(constant);

        if (this.peek().value === "(") this.skipBalanced("(", ")");
        if (this.peek().value === "{") this.skipBalanced("{", "}");

        if (this.match(",")) continue;
        if (this.match(";")) break;
        if (this.peek().value === "}") break;

        while (!this.isEof() && !["}", ",", ";"].includes(this.peek().value)) {
          this.advance();
        }
        if (this.match(",")) continue;
        if (this.match(";")) break;
      } else {
        this.advance();
      }
    }

    this.parseClassBody(model);
  }

  private parseClassBody(model: JavaClass): void {
    while (!this.isEof() && this.peek().value !== "}") {
      const start = this.pos;
      const annotations = this.parseAnnotations();
      const modifiers = this.parseModifiers();

      if (TYPE_KEYWORDS.has(this.peek().value)) {
        const nested = this.parseTypeDeclaration(annotations, modifiers);
        if (nested) model.nested.push(nested);
      } else {
        this.parseMember(model, annotations, modifiers);
      }

      if (this.pos === start) this.advance();
    }

    this.match("}");
  }

  private parseMember(
    model: JavaClass,
    annotations: Annotation[],
    modifiers: string[],
  ): void {
    if (this.match("{")) {
      this.skipToMatchingBrace();
      return;
    }
    if (this.match(";")) return;

    if (this.peek().value === "<") {
      this.skipBalancedAngle();
      this.skipStatementOrBlock();
      return;
    }

    const start = this.pos;
    const type = this.parseType();
    if (!type) {
      this.recoverMember(start);
      return;
    }

    if (this.peek().value === "(") {
      this.skipMethodAfterType();
      return;
    }

    const nameToken = this.peek();
    if (nameToken.kind !== "identifier") {
      this.recoverMember(start);
      return;
    }
    this.advance();

    let fieldType = type;
    while (this.peek().value === "[" && this.peek(1).value === "]") {
      this.advance();
      this.advance();
      fieldType = { kind: "array", element: fieldType };
    }

    if (this.peek().value === "(") {
      this.skipMethodAfterType();
      return;
    }

    const declarations: Array<{ name: string; type: JavaType; line: number }> =
      [{ name: nameToken.value, type: fieldType, line: nameToken.line }];

    while (true) {
      if (this.peek().value === "=") this.skipInitializer();

      if (this.peek().value !== ",") break;
      this.advance();

      const nextName = this.peek();
      if (nextName.kind !== "identifier") break;
      this.advance();

      let nextType = type;
      while (this.peek().value === "[" && this.peek(1).value === "]") {
        this.advance();
        this.advance();
        nextType = { kind: "array", element: nextType };
      }
      declarations.push({
        name: nextName.value,
        type: nextType,
        line: nextName.line,
      });
    }

    this.match(";");

    for (const declaration of declarations) {
      this.addField(
        model,
        declaration.name,
        declaration.type,
        annotations,
        modifiers,
        declaration.line,
      );
    }
  }

  private addField(
    model: JavaClass,
    name: string,
    type: JavaType,
    annotations: Annotation[],
    modifiers: string[],
    line: number,
  ): void {
    if (name === "serialVersionUID") return;
    if (modifiers.includes("static") || modifiers.includes("transient")) {
      return;
    }
    if (
      annotations.some(
        (annotation) => simpleAnnotationName(annotation.name) === "JsonIgnore",
      )
    ) {
      return;
    }

    const jsonAnnotation = annotations.find((annotation) => {
      const namePart = simpleAnnotationName(annotation.name);
      return (
        (namePart === "JsonProperty" || namePart === "SerializedName") &&
        annotation.strings.length > 0
      );
    });

    model.fields.push({
      name,
      jsonName: jsonAnnotation?.strings[0],
      type,
      line,
    });
  }

  private parseType(): JavaType | null {
    this.parseAnnotations();

    if (this.peek().value === "?") {
      this.advance();
      let bound: JavaType | undefined;
      if (
        this.peek().value === "extends" ||
        this.peek().value === "super"
      ) {
        this.advance();
        bound = this.parseType() ?? undefined;
      }
      return { kind: "wildcard", bound };
    }

    const token = this.peek();
    if (token.kind !== "identifier") return null;
    this.advance();

    let name = token.value;
    while (
      this.peek().value === "." &&
      this.peek(1).kind === "identifier"
    ) {
      this.advance();
      name += `.${this.advance().value}`;
    }

    const args: JavaType[] = [];
    if (this.peek().value === "<") {
      this.advance();
      let guard = 0;
      while (
        !this.isEof() &&
        this.peek().value !== ">" &&
        guard < 200
      ) {
        const arg = this.parseType();
        if (arg) {
          args.push(arg);
        } else {
          this.advance();
        }

        if (this.match(",")) {
          guard += 1;
          continue;
        }
        if (this.peek().value !== ">") {
          guard += 1;
          if (this.peek().value !== ",") break;
        }
      }
      this.match(">");
    }

    let type: JavaType = PRIMITIVES.has(name)
      ? { kind: "primitive", name }
      : { kind: "named", name, args };

    while (this.peek().value === "[" && this.peek(1).value === "]") {
      this.advance();
      this.advance();
      type = { kind: "array", element: type };
    }

    if (
      this.peek().value === "." &&
      this.peek(1).value === "." &&
      this.peek(2).value === "."
    ) {
      this.advance();
      this.advance();
      this.advance();
      type = { kind: "array", element: type };
    }

    return type;
  }

  private parseAnnotations(): Annotation[] {
    const annotations: Annotation[] = [];

    while (this.peek().value === "@" && this.peek(1).value !== "interface") {
      const line = this.peek().line;
      this.advance();

      let name = "";
      if (this.peek().kind === "identifier") {
        name = this.advance().value;
        while (
          this.peek().value === "." &&
          this.peek(1).kind === "identifier"
        ) {
          this.advance();
          name += `.${this.advance().value}`;
        }
      }

      const strings: string[] = [];
      if (this.peek().value === "(") {
        const start = this.pos;
        this.skipBalanced("(", ")");
        for (let index = start; index < this.pos; index += 1) {
          if (this.tokens[index].kind === "string") {
            strings.push(this.tokens[index].value);
          }
        }
      }

      annotations.push({ name, strings, line });
    }

    return annotations;
  }

  private parseModifiers(): string[] {
    const modifiers: string[] = [];

    while (!this.isEof()) {
      if (MODIFIERS.has(this.peek().value)) {
        modifiers.push(this.advance().value);
        continue;
      }
      if (
        this.peek().value === "non" &&
        this.peek(1).value === "-" &&
        this.peek(2).value === "sealed"
      ) {
        modifiers.push("non-sealed");
        this.advance();
        this.advance();
        this.advance();
        continue;
      }
      break;
    }

    return modifiers;
  }

  private skipUntilOpenBrace(): void {
    while (!this.isEof()) {
      if (this.peek().value === "{") return;
      if (this.peek().value === ";") {
        this.advance();
        return;
      }
      this.advance();
    }
  }

  private skipMethodAfterType(): void {
    if (this.peek().value === "(") this.skipBalanced("(", ")");

    if (this.peek().value === "throws") {
      while (
        !this.isEof() &&
        this.peek().value !== "{" &&
        this.peek().value !== ";"
      ) {
        this.advance();
      }
    }

    if (this.peek().value === "{") {
      this.skipBalanced("{", "}");
    } else {
      this.match(";");
    }
  }

  private skipStatementOrBlock(): void {
    while (!this.isEof()) {
      if (this.peek().value === "}") return;
      if (this.peek().value === ";") {
        this.advance();
        return;
      }
      if (this.peek().value === "{") {
        this.skipBalanced("{", "}");
        return;
      }
      this.advance();
    }
  }

  private skipInitializer(): void {
    let depth = 0;

    while (!this.isEof()) {
      const value = this.peek().value;
      if (value === "(" || value === "[" || value === "{") {
        depth += 1;
        this.advance();
        continue;
      }
      if (value === ")" || value === "]" || value === "}") {
        if (depth === 0) return;
        depth -= 1;
        this.advance();
        continue;
      }
      if (value === ";" && depth === 0) return;
      if (value === "," && depth === 0) return;
      this.advance();
    }
  }

  private recoverMember(start: number): void {
    if (this.pos === start) this.advance();

    while (!this.isEof()) {
      if (this.peek().value === "}") return;
      if (this.peek().value === ";") {
        this.advance();
        return;
      }
      if (this.peek().value === "{") {
        this.skipBalanced("{", "}");
        return;
      }
      this.advance();
    }
  }

  private recoverDeclaration(): void {
    while (!this.isEof()) {
      if (this.peek().value === "{") {
        this.skipBalanced("{", "}");
        return;
      }
      if (this.peek().value === ";") {
        this.advance();
        return;
      }
      this.advance();
    }
  }

  private skipToMatchingBrace(): void {
    let depth = 1;
    while (!this.isEof()) {
      if (this.peek().value === "{") depth += 1;
      if (this.peek().value === "}") {
        depth -= 1;
        this.advance();
        if (depth === 0) return;
        continue;
      }
      this.advance();
    }
  }

  private skipBalanced(open: string, close: string): void {
    if (this.peek().value !== open) return;
    let depth = 0;

    while (!this.isEof()) {
      if (this.peek().value === open) {
        depth += 1;
        this.advance();
        continue;
      }
      if (this.peek().value === close) {
        depth -= 1;
        this.advance();
        if (depth <= 0) return;
        continue;
      }
      this.advance();
    }
  }

  private skipBalancedAngle(): void {
    if (this.peek().value !== "<") return;
    let depth = 0;

    while (!this.isEof()) {
      const value = this.peek().value;
      if (value === "<") depth += 1;
      if (value === ">") {
        depth -= 1;
        this.advance();
        if (depth <= 0) return;
        continue;
      }
      this.advance();
    }
  }

  private match(value: string): boolean {
    if (this.peek().value !== value) return false;
    this.advance();
    return true;
  }

  private peek(offset = 0): JavaToken {
    const index = Math.min(this.pos + offset, this.tokens.length - 1);
    return this.tokens[index];
  }

  private advance(): JavaToken {
    const token = this.peek();
    if (token.kind !== "eof") this.pos += 1;
    return token;
  }

  private isEof(): boolean {
    return this.peek().kind === "eof";
  }
}

interface SampleContext {
  options: JavaToJsonOptions;
  classMap: Map<string, JavaClass>;
  diagnostics: Diagnostic[];
  warnedTypes: Set<string>;
}

function collectClasses(
  classes: JavaClass[],
  map: Map<string, JavaClass>,
): void {
  for (const javaClass of classes) {
    if (!map.has(javaClass.name)) map.set(javaClass.name, javaClass);
    collectClasses(javaClass.nested, map);
  }
}

function findClass(
  classes: JavaClass[],
  name: string,
): JavaClass | undefined {
  for (const javaClass of classes) {
    if (javaClass.name === name) return javaClass;
    const nested = findClass(javaClass.nested, name);
    if (nested) return nested;
  }
  return undefined;
}

function arraySample(
  element: JavaType | undefined,
  ctx: SampleContext,
  stack: string[],
  line?: number,
): unknown[] {
  if (!ctx.options.sampleArrays || !element) return [];
  return [sampleForType(element, ctx, stack, line)];
}

function sampleForClass(
  javaClass: JavaClass,
  ctx: SampleContext,
  stack: string[],
  line?: number,
): unknown {
  if (javaClass.kind === "enum") {
    return javaClass.enumConstants[0] ?? "UNKNOWN";
  }

  if (stack.includes(javaClass.name)) {
    if (!ctx.warnedTypes.has(`recursive:${javaClass.name}`)) {
      ctx.warnedTypes.add(`recursive:${javaClass.name}`);
      ctx.diagnostics.push({
        level: "warning",
        message: `Recursive type "${javaClass.name}" was replaced with null to avoid an infinite sample.`,
        line,
      });
    }
    return null;
  }

  const nextStack = [...stack, javaClass.name];
  const object: Record<string, unknown> = {};

  for (const field of javaClass.fields) {
    const key =
      ctx.options.useJsonProperty && field.jsonName
        ? field.jsonName
        : field.name;
    const value = sampleForType(field.type, ctx, nextStack, field.line);
    if (value === null && !ctx.options.includeNulls) continue;
    object[key] = value;
  }

  return object;
}

function sampleForType(
  type: JavaType,
  ctx: SampleContext,
  stack: string[],
  line?: number,
): unknown {
  switch (type.kind) {
    case "primitive":
      switch (type.name) {
        case "boolean":
          return false;
        case "char":
          return "a";
        case "float":
        case "double":
          return 0.0;
        case "void":
          return null;
        default:
          return 0;
      }

    case "array":
      return arraySample(type.element, ctx, stack, line);

    case "wildcard":
      return type.bound
        ? sampleForType(type.bound, ctx, stack, line)
        : null;

    case "named": {
      const name = simpleName(type.name);

      if (STRING_LIKE.has(name)) return "string";
      if (name === "Boolean") return false;
      if (INTEGER_LIKE.has(name)) return 0;
      if (DECIMAL_LIKE.has(name)) return 0.0;
      if (LIST_LIKE.has(name)) {
        return arraySample(type.args[0], ctx, stack, line);
      }
      if (MAP_LIKE.has(name)) return {};
      if (name === "Optional") {
        return type.args[0]
          ? sampleForType(type.args[0], ctx, stack, line)
          : null;
      }
      if (name === "Object" || name === "Void") return null;

      const javaClass = ctx.classMap.get(name);
      if (javaClass) return sampleForClass(javaClass, ctx, stack, line);

      if (!ctx.warnedTypes.has(type.name)) {
        ctx.warnedTypes.add(type.name);
        ctx.diagnostics.push({
          level: "warning",
          message: `Type "${type.name}" was not found in this file; the sample uses null. Upload its class or add a nested class to resolve it.`,
          line,
        });
      }
      return null;
    }

    default:
      return null;
  }
}

export function javaToJson(
  input: string,
  options: JavaToJsonOptions,
): ConversionResult {
  if (!input.trim()) {
    return {
      output: "",
      diagnostics: [
        {
          level: "error",
          message:
            "Paste or upload a Java source file to generate a JSON sample.",
        },
      ],
      stats: { classes: 0, fields: 0, lines: 0, characters: 0 },
    };
  }

  const parser = new JavaParser(input);
  const classes = parser.parse();
  const classNames = classes.map((javaClass) => javaClass.name);

  if (classes.length === 0) {
    return {
      output: "",
      diagnostics: [
        {
          level: "error",
          message:
            "No Java class or record declaration was found. Paste a class such as `public class Person { ... }`.",
        },
      ],
      stats: { classes: 0, fields: 0, lines: 0, characters: 0 },
    };
  }

  const diagnostics: Diagnostic[] = [];
  let rootClass: JavaClass | undefined;

  if (options.rootClass.trim()) {
    rootClass = findClass(classes, options.rootClass.trim());
    if (!rootClass) {
      diagnostics.push({
        level: "error",
        message: `Root class "${options.rootClass.trim()}" was not found. Choose one of: ${classNames.join(", ")}.`,
      });
    }
  } else {
    rootClass =
      classes.find((javaClass) => javaClass.kind !== "interface") ?? classes[0];
  }

  if (!rootClass) {
    return {
      output: "",
      diagnostics,
      stats: { classes: 0, fields: 0, lines: 0, characters: 0 },
      classNames,
    };
  }

  const classMap = new Map<string, JavaClass>();
  collectClasses(classes, classMap);

  const ctx: SampleContext = {
    options,
    classMap,
    diagnostics,
    warnedTypes: new Set<string>(),
  };

  const sample =
    rootClass.kind === "enum"
      ? rootClass.enumConstants[0] ?? "UNKNOWN"
      : sampleForClass(rootClass, ctx, [], rootClass.line);

  const output = `${JSON.stringify(sample, null, options.indent)}\n`;
  const fieldCount = [...classMap.values()].reduce(
    (total, javaClass) => total + javaClass.fields.length,
    0,
  );

  return {
    output,
    diagnostics,
    stats: {
      classes: classMap.size,
      fields: fieldCount,
      lines: output.split(/\r\n|\r|\n/).length,
      characters: output.length,
    },
    classNames,
  };
}
