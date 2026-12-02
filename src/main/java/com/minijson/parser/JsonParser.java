package com.minijson.parser;

import com.minijson.core.JsonArray;
import com.minijson.core.JsonBoolean;
import com.minijson.core.JsonNull;
import com.minijson.core.JsonNumber;
import com.minijson.core.JsonObject;
import com.minijson.core.JsonString;
import com.minijson.core.JsonValue;
import com.minijson.exception.JsonParseException;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

/**
 * Strict recursive-descent JSON parser.
 *
 * <p>Comments and trailing commas are rejected, duplicate object names use
 * the last value, and nesting is limited by {@link #MAX_DEPTH}.</p>
 */
public final class JsonParser {
    public static final int MAX_DEPTH = 512;

    private JsonTokenizer tokenizer;
    private Token current;
    private int depth;

    public JsonParser() {}

    /** Parses one JSON document from text. */
    public JsonValue parse(String text) throws JsonParseException {
        Objects.requireNonNull(text, "JSON text must not be null");
        try {
            return parse(new StringReader(text));
        } catch (IOException e) {
            throw new JsonParseException("Unexpected I/O error while reading JSON string", e);
        }
    }

    /**
     * Parses one document without closing the caller-owned reader.
     */
    public JsonValue parse(Reader reader) throws IOException, JsonParseException {
        Objects.requireNonNull(reader, "Reader must not be null");
        this.tokenizer = new JsonTokenizer(reader);
        this.depth = 0;
        this.current = tokenizer.nextToken();

        JsonValue value = parseValue();
        if (current.getType() != TokenType.EOF) {
            throw error("Unexpected trailing content");
        }
        return value;
    }

    /** Parses a UTF-8 file and closes the reader opened for it. */
    public JsonValue parse(Path path) throws IOException, JsonParseException {
        Objects.requireNonNull(path, "Path must not be null");
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            return parse(reader);
        }
    }

    private JsonValue parseValue() throws IOException, JsonParseException {
        switch (current.getType()) {
            case BEGIN_OBJECT:
                return parseObject();
            case BEGIN_ARRAY:
                return parseArray();
            case STRING: {
                String text = current.getText();
                advance();
                return new JsonString(text);
            }
            case NUMBER: {
                String text = current.getText();
                JsonNumber number;
                try {
                    number = new JsonNumber(text);
                } catch (NumberFormatException e) {
                    JsonParseException ex = error("Invalid number '" + text + "'");
                    ex.initCause(e);
                    throw ex;
                }
                advance();
                return number;
            }
            case TRUE:
                advance();
                return JsonBoolean.TRUE;
            case FALSE:
                advance();
                return JsonBoolean.FALSE;
            case NULL:
                advance();
                return JsonNull.INSTANCE;
            default:
                throw error("Expected a JSON value but found " + current.getType());
        }
    }

    private JsonObject parseObject() throws IOException, JsonParseException {
        depth++;
        try {
            if (depth > MAX_DEPTH) {
                throw error("Maximum nesting depth exceeded");
            }
            expect(TokenType.BEGIN_OBJECT, "'{'");

            JsonObject object = new JsonObject();
            if (current.getType() == TokenType.END_OBJECT) {
                advance();
                return object;
            }

            while (true) {
                if (current.getType() != TokenType.STRING) {
                    throw error("Expected object key string but found " + current.getType());
                }
                String key = current.getText();
                advance();

                expect(TokenType.COLON, "':' after object key");
                JsonValue value = parseValue();

                // Duplicate keys: last value wins
                object.put(key, value);

                if (current.getType() == TokenType.COMMA) {
                    advance();
                    if (current.getType() == TokenType.END_OBJECT) {
                        throw error("Trailing comma is not allowed in an object");
                    }
                } else if (current.getType() == TokenType.END_OBJECT) {
                    advance();
                    break;
                } else {
                    throw error("Expected ',' or '}' but found " + current.getType());
                }
            }
            return object;
        } finally {
            depth--;
        }
    }

    private JsonArray parseArray() throws IOException, JsonParseException {
        depth++;
        try {
            if (depth > MAX_DEPTH) {
                throw error("Maximum nesting depth exceeded");
            }
            expect(TokenType.BEGIN_ARRAY, "'['");

            JsonArray array = new JsonArray();
            if (current.getType() == TokenType.END_ARRAY) {
                advance();
                return array;
            }

            while (true) {
                array.add(parseValue());

                if (current.getType() == TokenType.COMMA) {
                    advance();
                    if (current.getType() == TokenType.END_ARRAY) {
                        throw error("Trailing comma is not allowed in an array");
                    }
                } else if (current.getType() == TokenType.END_ARRAY) {
                    advance();
                    break;
                } else {
                    throw error("Expected ',' or ']' but found " + current.getType());
                }
            }
            return array;
        } finally {
            depth--;
        }
    }

    private void expect(TokenType type, String description) throws IOException, JsonParseException {
        if (current.getType() != type) {
            throw error("Expected " + description + " but found " + current.getType());
        }
        advance();
    }

    private void advance() throws IOException, JsonParseException {
        current = tokenizer.nextToken();
    }

    private JsonParseException error(String message) {
        return new JsonParseException(message, current.getLine(), current.getColumn(), current.getIndex());
    }
}