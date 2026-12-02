const RESERVED_WORDS = new Set([
  "abstract",
  "assert",
  "boolean",
  "break",
  "byte",
  "case",
  "catch",
  "char",
  "class",
  "const",
  "continue",
  "default",
  "do",
  "double",
  "else",
  "enum",
  "extends",
  "final",
  "finally",
  "float",
  "for",
  "goto",
  "if",
  "implements",
  "import",
  "instanceof",
  "int",
  "interface",
  "long",
  "native",
  "new",
  "package",
  "private",
  "protected",
  "public",
  "return",
  "short",
  "static",
  "strictfp",
  "super",
  "switch",
  "synchronized",
  "this",
  "throw",
  "throws",
  "transient",
  "try",
  "void",
  "volatile",
  "while",
  "true",
  "false",
  "null",
  "record",
  "sealed",
  "permits",
  "non-sealed",
  "var",
  "yield",
  "when",
]);

export function splitWords(value: string): string[] {
  const normalized = value
    .replace(/([a-z0-9])([A-Z])/g, "$1 $2")
    .replace(/([A-Z]+)([A-Z][a-z])/g, "$1 $2")
    .replace(/[^A-Za-z0-9$]+/g, " ")
    .trim();

  return normalized ? normalized.split(/\s+/) : [];
}

function titleCase(word: string): string {
  if (!word) return "";
  return word.charAt(0).toUpperCase() + word.slice(1).toLowerCase();
}

export function toPascalCase(value: string): string {
  const words = splitWords(value);
  if (words.length === 0) return "";
  return words.map(titleCase).join("");
}

export function toCamelCase(value: string): string {
  const pascal = toPascalCase(value);
  if (!pascal) return "";
  return pascal.charAt(0).toLowerCase() + pascal.slice(1);
}

export function toClassName(value: string, fallback = "Generated"): string {
  let name = toPascalCase(value) || fallback;
  if (/^[0-9]/.test(name)) name = `_${name}`;
  if (RESERVED_WORDS.has(name.toLowerCase())) name = `${name}_`;
  return name;
}

export function toFieldName(value: string): string {
  let name = toCamelCase(value) || "value";
  name = name.replace(/[^A-Za-z0-9_$]/g, "_");
  if (/^[0-9]/.test(name)) name = `_${name}`;
  if (RESERVED_WORDS.has(name)) name = `${name}_`;
  return name;
}

export function uniqueName(base: string, used: Set<string>): string {
  if (!used.has(base)) {
    used.add(base);
    return base;
  }

  let suffix = 2;
  while (used.has(`${base}${suffix}`)) suffix += 1;
  const result = `${base}${suffix}`;
  used.add(result);
  return result;
}

export function singularize(word: string): string {
  const lower = word.toLowerCase();
  if (lower.endsWith("ies") && word.length > 3) {
    return `${word.slice(0, -3)}y`;
  }
  if (lower.endsWith("ses") && word.length > 3) {
    return word.slice(0, -2);
  }
  if (
    lower.endsWith("s") &&
    !lower.endsWith("ss") &&
    !lower.endsWith("us") &&
    word.length > 1
  ) {
    return word.slice(0, -1);
  }
  return word;
}

export function isValidPackageName(value: string): boolean {
  return /^[A-Za-z_$][A-Za-z0-9_$]*(\.[A-Za-z_$][A-Za-z0-9_$]*)*$/.test(value);
}

export function sanitizePackageName(value: string): string {
  return value
    .split(".")
    .map((segment) => segment.replace(/[^A-Za-z0-9_$]/g, ""))
    .map((segment) => (/^[0-9]/.test(segment) ? `_${segment}` : segment))
    .filter(Boolean)
    .join(".");
}

export function escapeForComment(value: string): string {
  return value.replace(/\*\//g, "* /");
}
