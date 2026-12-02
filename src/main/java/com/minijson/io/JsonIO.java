package com.minijson.io;

import com.minijson.core.JsonValue;
import com.minijson.exception.JsonFileException;
import com.minijson.exception.JsonParseException;
import com.minijson.parser.JsonParser;
import com.minijson.writer.JsonWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Objects;

/**
 * Convenience methods for parsing and serializing JSON.
 *
 * <p>Caller-provided streams remain open; path overloads own and close their
 * UTF-8 streams. File I/O failures are wrapped while parse errors pass
 * through unchanged.</p>
 */
public final class JsonIO {
    private JsonIO() {}

    /** Parses a JSON string. */
    public static JsonValue read(String json) throws JsonParseException {
        Objects.requireNonNull(json, "JSON text must not be null");
        return new JsonParser().parse(json);
    }

    /** Parses from a caller-owned reader without closing it. */
    public static JsonValue read(Reader reader) throws IOException, JsonParseException {
        Objects.requireNonNull(reader, "Reader must not be null");
        return new JsonParser().parse(reader);
    }

    /** Reads and parses a UTF-8 file, preserving parse errors separately. */
    public static JsonValue read(Path path) throws JsonFileException, JsonParseException {
        Objects.requireNonNull(path, "Path must not be null");
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            return new JsonParser().parse(reader);
        } catch (IOException e) {
            throw new JsonFileException("Could not read JSON file: " + path, e);
        }
    }

    /** Writes to a caller-owned writer and flushes it without closing it. */
    public static void write(JsonValue value, Writer writer, boolean pretty) throws IOException {
        Objects.requireNonNull(value, "JsonValue must not be null");
        Objects.requireNonNull(writer, "Writer must not be null");
        JsonWriter jsonWriter = new JsonWriter(writer, pretty, 2);
        value.write(jsonWriter);
        jsonWriter.flush();
    }

    public static void write(JsonValue value, Writer writer) throws IOException {
        write(value, writer, false);
    }

    /** Writes a UTF-8 file, replacing its existing contents. */
    public static void write(JsonValue value, Path path, boolean pretty) throws JsonFileException {
        Objects.requireNonNull(value, "JsonValue must not be null");
        Objects.requireNonNull(path, "Path must not be null");
        try (Writer writer = Files.newBufferedWriter(
                path,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE)) {
            JsonWriter jsonWriter = new JsonWriter(writer, pretty, 2);
            value.write(jsonWriter);
            jsonWriter.flush();
        } catch (IOException e) {
            throw new JsonFileException("Could not write JSON file: " + path, e);
        }
    }

    public static void write(JsonValue value, Path path) throws JsonFileException {
        write(value, path, false);
    }
}
