package com.minijson.test;

import com.minijson.core.JsonArray;
import com.minijson.core.JsonNumber;
import com.minijson.core.JsonObject;
import com.minijson.core.JsonString;
import com.minijson.core.JsonValue;
import com.minijson.exception.JsonParseException;
import com.minijson.io.JsonIO;
import com.minijson.parser.JsonParser;
import java.nio.file.Path;
import java.util.List;

public final class ParserTest {
    private ParserTest() {}

    public static void runAll() throws Exception {
        parsesValidValuesAndFiles();
        parsesWhitespaceNumbersAndUnicode();
        rejectsInvalidJsonAndReportsPosition();
        enforcesDepthLimitAndCanBeReused();
    }

    private static void parsesValidValuesAndFiles() throws Exception {
        JsonParser parser = new JsonParser();
        Assert.assertEquals("{}", parser.parse("{}").toJson());
        Assert.assertEquals("[]", parser.parse("[]").toJson());
        Assert.assertEquals("true", parser.parse("true").toJson());
        Assert.assertEquals("\"text\"", parser.parse("\"text\"").toJson());
        Assert.assertEquals("[1,2,3]", parser.parse("[1,2,3]").toJson());
        Assert.assertEquals("{\"a\":{\"b\":[true,false,null]}}",
                parser.parse("{\"a\":{\"b\":[true,false,null]}}").toJson());
        Assert.assertEquals(new JsonNumber(2),
                ((JsonObject) parser.parse("{\"a\":1,\"a\":2}")).get("a"));

        for (String file : List.of("config.json", "person.json", "array.json")) {
            JsonValue parsed = parser.parse(Path.of("data", file));
            JsonValue reparsed = parser.parse(parsed.toJson());
            Assert.assertEquals(parsed, reparsed);
        }
    }

    private static void parsesWhitespaceNumbersAndUnicode() throws Exception {
        JsonValue whitespace = JsonIO.read(" \t\r\n { \"x\" : [ 0, -0, 1, -1, 1.0, 1e3, 1E-3, 123456789012345678901234567890 ] } \r\n");
        Assert.assertEquals(8, ((JsonArray) ((JsonObject) whitespace).get("x")).size());
        Assert.assertEquals(0, new JsonNumber("-0").compareTo(new JsonNumber("0")));

        String decoded = new JsonString(
                "quote\" slash\\ back\b form\f line\n return\r tab\t").getValue();
        JsonValue escaped = JsonIO.read("\"quote\\\" slash\\\\ back\\b form\\f line\\n return\\r tab\\t\"");
        Assert.assertEquals(decoded, ((JsonString) escaped).getValue());
        Assert.assertEquals("😀", ((JsonString) JsonIO.read("\"\\uD83D\\uDE00\"")).getValue());
        Assert.assertEquals("é", ((JsonString) JsonIO.read("\"\\u00e9\"")).getValue());

        String crlf = "{\r\n\"x\": @\r\n}";
        JsonParseException error = Assert.assertThrows(JsonParseException.class,
                () -> JsonIO.read(crlf));
        Assert.assertTrue(error.getMessage().contains("line 2"), "CRLF should count as one line");
        Assert.assertTrue(error.getMessage().contains("column 6"), "Error should report column");
    }

    private static void rejectsInvalidJsonAndReportsPosition() {
        List<String> invalid = List.of(
                "", "{", "[", "{\"a\":1,}", "[1,2,]", "{\"a\" 1}", "{\"a\"}",
                "{a:1}", "{'a':1}", "/* comment */ null", "01", "1.", "1e",
                "+1", ".5", "NaN", "truex", "1 trailing", "\"unterminated",
                "\"bad\\q\"", "\"raw\nnewline\"", "{\"a\":1} {}",
                "\"\\u" + Character.toString((char) 0x0661) + "234\"");
        for (String text : invalid) {
            JsonParseException error = Assert.assertThrows(JsonParseException.class,
                    () -> JsonIO.read(text));
            Assert.assertTrue(error.getLine() > 0, "Line should be present for: " + text);
            Assert.assertTrue(error.getColumn() > 0, "Column should be present for: " + text);
            Assert.assertTrue(error.getMessage().contains("line ")
                            && error.getMessage().contains("column "),
                    "Position should appear in parse message for: " + text);
        }
    }

    private static void enforcesDepthLimitAndCanBeReused() throws Exception {
        JsonParser parser = new JsonParser();
        String valid = "[".repeat(512) + "0" + "]".repeat(512);
        Assert.assertNotNull(parser.parse(valid), "512 levels should be accepted");
        String tooDeep = "[".repeat(513) + "0" + "]".repeat(513);
        JsonParseException error = Assert.assertThrows(JsonParseException.class,
                () -> parser.parse(tooDeep));
        Assert.assertTrue(error.getMessage().contains("Maximum nesting depth"),
                "Over-limit nesting should have the depth error");
        Assert.assertEquals("{\"ok\":true}", parser.parse("{\"ok\":true}").toJson());

        String largeArray = "[" + "1,".repeat(9_999) + "1]";
        JsonArray values = (JsonArray) parser.parse(largeArray);
        Assert.assertEquals(10_000, values.size());
        Assert.assertEquals(values.size(), ((JsonArray) parser.parse(values.toJson())).size());

        String hundredLevels = "[".repeat(100) + "0" + "]".repeat(100);
        Assert.assertNotNull(parser.parse(hundredLevels),
                "100-level nesting should parse and serialize");
        Assert.assertNotNull(parser.parse(parser.parse(hundredLevels).toJson()),
                "100-level nesting should round-trip");
    }
}
