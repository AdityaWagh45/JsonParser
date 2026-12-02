package com.minijson.test;

import com.minijson.core.JsonObject;
import com.minijson.core.JsonValue;
import com.minijson.exception.JsonFileException;
import com.minijson.exception.JsonParseException;
import com.minijson.io.JsonIO;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.io.StringWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class IoTest {
    private IoTest() {}

    public static void runAll() throws Exception {
        readsAndWritesUtf8Files();
        preservesStreamOwnershipAndExceptionCauses();
    }

    private static void readsAndWritesUtf8Files() throws Exception {
        Path directory = Files.createTempDirectory("minijson-io-test-");
        Path nestedDirectory = directory.resolve("nested").resolve("folder");
        Files.createDirectories(nestedDirectory);
        Path file = nestedDirectory.resolve("value.json");
        JsonValue expected = new JsonObject().put("greeting", "café 東京 😀");
        try {
            JsonIO.write(expected, file, true);
            Assert.assertEquals(expected, JsonIO.read(file));
            Assert.assertTrue(Files.readString(file, StandardCharsets.UTF_8).contains("café 東京 😀"),
                    "File should be UTF-8 encoded");

            JsonIO.write(expected, file);
            Assert.assertEquals(expected.toJson(), Files.readString(file, StandardCharsets.UTF_8));
            Assert.assertEquals(expected, JsonIO.read(file));

            Files.writeString(file, "{\"stale\":\"content that should be truncated\"}",
                    StandardCharsets.UTF_8);
            JsonIO.write(expected, file);
            Assert.assertEquals(expected.toJson(), Files.readString(file, StandardCharsets.UTF_8));
        } finally {
            Files.deleteIfExists(file);
            Files.deleteIfExists(nestedDirectory);
            Files.deleteIfExists(nestedDirectory.getParent());
            Files.deleteIfExists(directory);
        }
    }

    private static void preservesStreamOwnershipAndExceptionCauses() throws Exception {
        TrackingReader reader = new TrackingReader("[1]");
        Assert.assertEquals("[1]", JsonIO.read(reader).toJson());
        Assert.assertFalse(reader.closed, "JsonIO.read(Reader) must not close caller reader");

        TrackingWriter writer = new TrackingWriter();
        JsonIO.write(new JsonObject().put("a", 1), writer);
        Assert.assertFalse(writer.closed, "JsonIO.write(Writer) must not close caller writer");
        Assert.assertTrue(writer.flushCount > 0, "Writer overload should flush");
        writer.write("x");
        Assert.assertTrue(writer.toString().endsWith("x"), "Caller writer remains usable");

        Path missing = Files.createTempDirectory("minijson-missing-").resolve("missing.json");
        JsonFileException missingError = Assert.assertThrows(JsonFileException.class,
                () -> JsonIO.read(missing));
        Assert.assertNotNull(missingError.getCause(), "Missing-file error should preserve cause");
        Assert.assertTrue(missingError.getCause() instanceof IOException,
                "Missing-file cause should be IOException");

        Path invalid = Files.createTempFile("minijson-invalid-", ".json");
        try {
            Files.writeString(invalid, "[1,]", StandardCharsets.UTF_8);
            JsonParseException parseError = Assert.assertThrows(JsonParseException.class,
                    () -> JsonIO.read(invalid));
            Assert.assertTrue(parseError.getLine() > 0, "Invalid-file error has a position");
        } finally {
            Files.deleteIfExists(invalid);
            Files.deleteIfExists(missing.getParent());
        }

        IOException expectedFailure = new IOException("writer failure");
        Writer failingWriter = new Writer() {
            @Override
            public void write(char[] chars, int offset, int length) throws IOException {
                throw expectedFailure;
            }

            @Override
            public void flush() {}

            @Override
            public void close() {}
        };
        IOException actualFailure = Assert.assertThrows(IOException.class,
                () -> JsonIO.write(new JsonObject().put("a", 1), failingWriter));
        Assert.assertEquals(expectedFailure, actualFailure);
    }

    private static final class TrackingReader extends StringReader {
        private boolean closed;

        private TrackingReader(String value) {
            super(value);
        }

        @Override
        public void close() {
            closed = true;
        }
    }

    private static final class TrackingWriter extends Writer {
        private final StringWriter buffer = new StringWriter();
        private boolean closed;
        private int flushCount;

        @Override
        public void write(char[] chars, int offset, int length) {
            buffer.write(chars, offset, length);
        }

        @Override
        public void flush() {
            flushCount++;
        }

        @Override
        public void close() {
            closed = true;
        }

        @Override
        public String toString() {
            return buffer.toString();
        }
    }
}
