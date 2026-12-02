export type JavaTokenKind =
  | "identifier"
  | "symbol"
  | "string"
  | "char"
  | "number"
  | "eof";

export interface JavaToken {
  kind: JavaTokenKind;
  value: string;
  raw: string;
  line: number;
  column: number;
  index: number;
}

const SYMBOLS = new Set(
  "{}()[]<>.,;:@=+-*/%&|^!~?".split(""),
);

function isIdentifierStart(char: string): boolean {
  return /[A-Za-z_$]/.test(char);
}

function isIdentifierPart(char: string): boolean {
  return /[A-Za-z0-9_$]/.test(char);
}

function decodeEscape(source: string, index: number): {
  value: string;
  consumed: number;
} {
  const next = source[index + 1];
  switch (next) {
    case "n":
      return { value: "\n", consumed: 2 };
    case "r":
      return { value: "\r", consumed: 2 };
    case "t":
      return { value: "\t", consumed: 2 };
    case "b":
      return { value: "\b", consumed: 2 };
    case "f":
      return { value: "\f", consumed: 2 };
    case "0":
      return { value: "\0", consumed: 2 };
    case "\\":
      return { value: "\\", consumed: 2 };
    case "\"":
      return { value: "\"", consumed: 2 };
    case "'":
      return { value: "'", consumed: 2 };
    case "u": {
      const hex = source.slice(index + 2, index + 6);
      if (/^[0-9a-fA-F]{4}$/.test(hex)) {
        return {
          value: String.fromCharCode(Number.parseInt(hex, 16)),
          consumed: 6,
        };
      }
      return { value: "u", consumed: 2 };
    }
    default:
      return { value: next ?? "", consumed: 2 };
  }
}

/**
 * A deliberately small Java lexer. It only needs to understand enough Java to
 * find type declarations, fields, records, annotations, and balanced blocks.
 */
export function lexJava(source: string): JavaToken[] {
  const tokens: JavaToken[] = [];
  let index = 0;
  let line = 1;
  let column = 1;

  const advance = (count = 1): void => {
    for (let i = 0; i < count && index < source.length; i += 1) {
      if (source[index] === "\n") {
        line += 1;
        column = 1;
      } else {
        column += 1;
      }
      index += 1;
    }
  };

  while (index < source.length) {
    const char = source[index];

    if (/\s/.test(char)) {
      advance();
      continue;
    }

    if (char === "/" && source[index + 1] === "/") {
      while (index < source.length && source[index] !== "\n") advance();
      continue;
    }

    if (char === "/" && source[index + 1] === "*") {
      advance(2);
      while (
        index < source.length &&
        !(source[index] === "*" && source[index + 1] === "/")
      ) {
        advance();
      }
      if (index < source.length) advance(2);
      continue;
    }

    if (char === "\"" && source[index + 1] === "\"" && source[index + 2] === "\"") {
      const startLine = line;
      const startColumn = column;
      const startIndex = index;
      advance(3);
      let value = "";
      while (index < source.length) {
        if (
          source[index] === "\"" &&
          source[index + 1] === "\"" &&
          source[index + 2] === "\""
        ) {
          advance(3);
          break;
        }
        if (source[index] === "\\") {
          const decoded = decodeEscape(source, index);
          value += decoded.value;
          advance(decoded.consumed);
        } else {
          value += source[index];
          advance();
        }
      }
      tokens.push({
        kind: "string",
        value,
        raw: source.slice(startIndex, index),
        line: startLine,
        column: startColumn,
        index: startIndex,
      });
      continue;
    }

    if (char === "\"" || char === "'") {
      const quote = char;
      const startLine = line;
      const startColumn = column;
      const startIndex = index;
      advance();
      let value = "";
      while (index < source.length && source[index] !== quote) {
        if (source[index] === "\\") {
          const decoded = decodeEscape(source, index);
          value += decoded.value;
          advance(decoded.consumed);
        } else {
          value += source[index];
          advance();
        }
      }
      if (source[index] === quote) advance();
      tokens.push({
        kind: quote === "\"" ? "string" : "char",
        value,
        raw: source.slice(startIndex, index),
        line: startLine,
        column: startColumn,
        index: startIndex,
      });
      continue;
    }

    if (/[0-9]/.test(char)) {
      const startLine = line;
      const startColumn = column;
      const startIndex = index;
      while (
        index < source.length &&
        /[0-9A-Fa-fxXbBeE._+-]/.test(source[index])
      ) {
        advance();
      }
      tokens.push({
        kind: "number",
        value: source.slice(startIndex, index),
        raw: source.slice(startIndex, index),
        line: startLine,
        column: startColumn,
        index: startIndex,
      });
      continue;
    }

    if (isIdentifierStart(char)) {
      const startLine = line;
      const startColumn = column;
      const startIndex = index;
      while (index < source.length && isIdentifierPart(source[index])) {
        advance();
      }
      tokens.push({
        kind: "identifier",
        value: source.slice(startIndex, index),
        raw: source.slice(startIndex, index),
        line: startLine,
        column: startColumn,
        index: startIndex,
      });
      continue;
    }

    if (SYMBOLS.has(char)) {
      tokens.push({
        kind: "symbol",
        value: char,
        raw: char,
        line,
        column,
        index,
      });
      advance();
      continue;
    }

    // Unknown characters are skipped. They are usually source formatting or
    // language features this lightweight parser does not need to understand.
    advance();
  }

  tokens.push({
    kind: "eof",
    value: "",
    raw: "",
    line,
    column,
    index,
  });

  return tokens;
}
