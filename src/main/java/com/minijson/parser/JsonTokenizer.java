package com.minijson.parser;

import com.minijson.exception.JsonParseException;
import java.io.IOException;
import java.io.Reader;
import java.util.Objects;

final class JsonTokenizer {
    private final Reader reader;
    private int line = 1;
    private int column = 1;
    private int index = 0;
    private int peeked = -2;        // -2 = empty buffer, -1 = EOF
    private boolean previousWasCR;  // prevents counting \r\n as two lines

    JsonTokenizer(Reader reader) {
        this.reader = Objects.requireNonNull(reader, "Reader must not be null");
    }

    Token nextToken() throws IOException, JsonParseException {
        if (index == 0 && peek() == '\uFEFF') {
            read(); // skip optional UTF-8 BOM at the very start
        }

        skipWhitespace();

        int startLine = line;
        int startCol = column;
        int startIdx = index;

        int ch = peek();
        if (ch == -1) {
            return new Token(TokenType.EOF, "", startLine, startCol, startIdx);
        }

        switch (ch) {
            case '{':
                read();
                return new Token(TokenType.BEGIN_OBJECT, "{", startLine, startCol, startIdx);
            case '}':
                read();
                return new Token(TokenType.END_OBJECT, "}", startLine, startCol, startIdx);
            case '[':
                read();
                return new Token(TokenType.BEGIN_ARRAY, "[", startLine, startCol, startIdx);
            case ']':
                read();
                return new Token(TokenType.END_ARRAY, "]", startLine, startCol, startIdx);
            case ',':
                read();
                return new Token(TokenType.COMMA, ",", startLine, startCol, startIdx);
            case ':':
                read();
                return new Token(TokenType.COLON, ":", startLine, startCol, startIdx);
            case '"':
                return readString(startLine, startCol, startIdx);
            case 't':
                return readLiteral("true", TokenType.TRUE, startLine, startCol, startIdx);
            case 'f':
                return readLiteral("false", TokenType.FALSE, startLine, startCol, startIdx);
            case 'n':
                return readLiteral("null", TokenType.NULL, startLine, startCol, startIdx);
            default:
                if (ch == '-' || isDigit(ch)) {
                    return readNumber(startLine, startCol, startIdx);
                }
                throw error("Unexpected character '" + (char) ch + "'", startLine, startCol, startIdx);
        }
    }

    private Token readString(int startLine, int startCol, int startIdx)
            throws IOException, JsonParseException {
        read(); // consume opening '"'
        StringBuilder sb = new StringBuilder();

        while (true) {
            int charLine = line;
            int charCol = column;
            int charIdx = index;

            int ch = read();
            if (ch == -1) {
                throw error("Unterminated string", startLine, startCol, startIdx);
            }
            if (ch == '"') {
                return new Token(TokenType.STRING, sb.toString(), startLine, startCol, startIdx);
            }
            if (ch < 0x20) {
                throw error("Unescaped control character in string", charLine, charCol, charIdx);
            }
            if (ch == '\\') {
                int escLine = line;
                int escCol = column;
                int escIdx = index;
                int esc = read();
                if (esc == -1) {
                    throw error("Unterminated escape sequence", startLine, startCol, startIdx);
                }
                switch (esc) {
                    case '"' -> sb.append('"');
                    case '\\' -> sb.append('\\');
                    case '/' -> sb.append('/');
                    case 'b' -> sb.append('\b');
                    case 'f' -> sb.append('\f');
                    case 'n' -> sb.append('\n');
                    case 'r' -> sb.append('\r');
                    case 't' -> sb.append('\t');
                    case 'u' -> sb.append(readUnicodeEscape(escLine, escCol, escIdx));
                    default -> throw error("Invalid escape sequence '\\" + (char) esc + "'",
                            escLine, escCol, escIdx);
                }
            } else {
                sb.append((char) ch);
            }
        }
    }

    private char readUnicodeEscape(int escLine, int escCol, int escIdx)
            throws IOException, JsonParseException {
        int codePoint = 0;
        for (int i = 0; i < 4; i++) {
            int hexChar = read();
            if (hexChar == -1) {
                throw error("Incomplete unicode escape sequence", escLine, escCol, escIdx);
            }
            int digit = hexValue(hexChar);
            if (digit == -1) {
                throw error("Invalid hex digit '" + (char) hexChar + "' in unicode escape",
                        escLine, escCol, escIdx);
            }
            codePoint = (codePoint * 16) + digit;
        }
        return (char) codePoint;
    }

    private Token readNumber(int startLine, int startCol, int startIdx)
            throws IOException, JsonParseException {
        StringBuilder sb = new StringBuilder();

        // 1. Optional leading minus
        if (peek() == '-') {
            sb.append((char) read());
        }

        // 2. Integer part
        int ch = peek();
        if (ch == '0') {
            sb.append((char) read());
            if (isDigit(peek())) {
                throw error("Leading zeros are not allowed in JSON numbers");
            }
        } else if (ch >= '1' && ch <= '9') {
            sb.append((char) read());
            while (isDigit(peek())) {
                sb.append((char) read());
            }
        } else {
            throw error("Expected digit in number");
        }

        // 3. Optional fractional part
        if (peek() == '.') {
            sb.append((char) read());
            if (!isDigit(peek())) {
                throw error("Expected digit after decimal point");
            }
            while (isDigit(peek())) {
                sb.append((char) read());
            }
        }

        // 4. Optional exponent part
        if (peek() == 'e' || peek() == 'E') {
            sb.append((char) read());
            if (peek() == '+' || peek() == '-') {
                sb.append((char) read());
            }
            if (!isDigit(peek())) {
                throw error("Expected digit in exponent");
            }
            while (isDigit(peek())) {
                sb.append((char) read());
            }
        }

        checkDelimiter();
        return new Token(TokenType.NUMBER, sb.toString(), startLine, startCol, startIdx);
    }

    private Token readLiteral(String expected, TokenType type,
                              int startLine, int startCol, int startIdx)
            throws IOException, JsonParseException {
        for (int i = 0; i < expected.length(); i++) {
            int ch = read();
            if (ch != expected.charAt(i)) {
                throw error("Invalid literal; expected '" + expected + "'",
                        startLine, startCol, startIdx);
            }
        }
        checkDelimiter();
        return new Token(type, expected, startLine, startCol, startIdx);
    }

    private void checkDelimiter() throws IOException, JsonParseException {
        int next = peek();
        if (next != -1 && !isWhitespace(next) && next != ',' && next != ']' && next != '}') {
            throw error("Invalid delimiter '" + (char) next + "' after token");
        }
    }

    private void skipWhitespace() throws IOException {
        while (isWhitespace(peek())) {
            read();
        }
    }

    private boolean isWhitespace(int ch) {
        return ch == ' ' || ch == '\t' || ch == '\n' || ch == '\r';
    }

    private boolean isDigit(int ch) {
        return ch >= '0' && ch <= '9';
    }

    private int hexValue(int ch) {
        if (ch >= '0' && ch <= '9') {
            return ch - '0';
        }
        if (ch >= 'a' && ch <= 'f') {
            return ch - 'a' + 10;
        }
        if (ch >= 'A' && ch <= 'F') {
            return ch - 'A' + 10;
        }
        return -1;
    }

    private int peek() throws IOException {
        if (peeked == -2) {
            peeked = reader.read();
        }
        return peeked;
    }

    private int read() throws IOException {
        int ch;
        if (peeked != -2) {
            ch = peeked;
            peeked = -2;
        } else {
            ch = reader.read();
        }

        if (ch == -1) {
            return -1;
        }

        index++;
        if (ch == '\r') {
            line++;
            column = 1;
            previousWasCR = true;
        } else if (ch == '\n') {
            if (!previousWasCR) {
                line++;
                column = 1;
            }
            previousWasCR = false;
        } else {
            column++;
            previousWasCR = false;
        }
        return ch;
    }

    private JsonParseException error(String message) {
        return new JsonParseException(message, line, column, index);
    }

    private JsonParseException error(String message, int errLine, int errCol, int errIdx) {
        return new JsonParseException(message, errLine, errCol, errIdx);
    }
}