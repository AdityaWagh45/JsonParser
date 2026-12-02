package com.minijson.test;

import com.minijson.core.JsonArray;
import com.minijson.core.JsonObject;
import com.minijson.writer.JsonWriter;
import java.io.IOException;
import java.io.StringWriter;

public final class WriterTest {
    private WriterTest() {}

    public static void runAll() throws IOException {
        compactEscapingAndPrettyOutput();
        rejectsInvalidWriterStates();
    }

    private static void compactEscapingAndPrettyOutput() throws IOException {
        String text = "quote\" slash\\ newline\n tab\t control\u0001";
        String expected = "\"quote\\\" slash\\\\ newline\\n tab\\t control\\u0001\"";
        StringWriter compactBuffer = new StringWriter();
        JsonWriter compact = new JsonWriter(compactBuffer);
        compact.value(text);
        compact.flush();
        Assert.assertEquals(expected, compactBuffer.toString());

        JsonObject nested = new JsonObject()
                .put("a", 1)
                .put("b", new JsonArray().add(2).add(3));
        Assert.assertEquals("{\n  \"a\": 1,\n  \"b\": [\n    2,\n    3\n  ]\n}",
                nested.toPrettyJson());
        Assert.assertEquals("{\"a\":1,\"b\":[2,3]}", nested.toJson());
        Assert.assertEquals("{\n  \"a\": 1\n}",
                new JsonObject().put("a", 1).toPrettyJson());
        Assert.assertEquals("{}", new JsonObject().toPrettyJson());
        Assert.assertEquals("[]", new JsonArray().toPrettyJson());
        Assert.assertThrows(IllegalArgumentException.class,
                () -> new JsonWriter(new StringWriter(), true, -1));
    }

    private static void rejectsInvalidWriterStates() {
        StringWriter buffer = new StringWriter();
        JsonWriter writer = new JsonWriter(buffer);
        Assert.assertThrows(IllegalStateException.class, () -> writer.name("outside"));

        Assert.assertThrows(IllegalStateException.class, () -> {
            JsonWriter arrayWriter = new JsonWriter(new StringWriter());
            arrayWriter.beginArray();
            arrayWriter.name("inside");
        });

        Assert.assertThrows(IllegalStateException.class, () -> {
            JsonWriter objectWriter = new JsonWriter(new StringWriter());
            objectWriter.beginObject();
            objectWriter.name("missing");
            objectWriter.endObject();
        });

        Assert.assertThrows(IllegalStateException.class, () -> {
            JsonWriter objectWriter = new JsonWriter(new StringWriter());
            objectWriter.beginObject();
            objectWriter.value(1L);
        });

        Assert.assertThrows(IllegalStateException.class, () -> {
            JsonWriter arrayWriter = new JsonWriter(new StringWriter());
            arrayWriter.beginArray();
            arrayWriter.endObject();
        });

        Assert.assertThrows(IllegalStateException.class, () -> {
            JsonWriter rootWriter = new JsonWriter(new StringWriter());
            rootWriter.value(1L);
            rootWriter.value(2L);
        });
    }
}
