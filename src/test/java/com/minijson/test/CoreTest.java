package com.minijson.test;

import com.minijson.core.JsonArray;
import com.minijson.core.JsonBoolean;
import com.minijson.core.JsonNull;
import com.minijson.core.JsonNumber;
import com.minijson.core.JsonObject;
import com.minijson.core.JsonString;
import com.minijson.core.JsonValue;
import java.util.Iterator;
import java.util.Map;

public final class CoreTest {
    private CoreTest() {}

    public static void runAll() {
        scalarSerializationAndEquality();
        containerBehaviorAndEquality();
        nullDistinctionAndEncapsulation();
    }

    private static void scalarSerializationAndEquality() {
        Assert.assertEquals("\"text\"", new JsonString("text").toJson());
        Assert.assertEquals("42", new JsonNumber(42).toJson());
        Assert.assertEquals("true", JsonBoolean.TRUE.toJson());
        Assert.assertEquals("null", JsonNull.INSTANCE.toJson());
        Assert.assertEquals(new JsonNumber(1), new JsonNumber(1.0));
        Assert.assertEquals(new JsonNumber(1).hashCode(), new JsonNumber(1.0).hashCode());
        Assert.assertThrows(IllegalArgumentException.class, () -> new JsonNumber(Double.NaN));
        Assert.assertThrows(IllegalArgumentException.class,
                () -> new JsonNumber(Double.POSITIVE_INFINITY));
        Assert.assertThrows(IllegalArgumentException.class,
                () -> new JsonNumber(Double.NEGATIVE_INFINITY));
    }

    private static void containerBehaviorAndEquality() {
        JsonArray emptyArray = new JsonArray();
        JsonObject emptyObject = new JsonObject();
        Assert.assertEquals("[]", emptyArray.toJson());
        Assert.assertEquals("{}", emptyObject.toJson());

        JsonArray array = new JsonArray().add(1).add("two").add(true).addNull();
        JsonArray sameArray = new JsonArray().add(1).add("two").add(true).addNull();
        Assert.assertEquals("[1,\"two\",true,null]", array.toJson());
        Assert.assertEquals(array, sameArray);
        Assert.assertEquals(array.hashCode(), sameArray.hashCode());

        JsonObject object = new JsonObject()
                .put("nested", new JsonArray().add(1).add(2))
                .putNull("nothing");
        JsonObject sameObject = new JsonObject()
                .put("nothing", JsonNull.INSTANCE)
                .put("nested", new JsonArray().add(1).add(2));
        Assert.assertEquals("{\"nested\":[1,2],\"nothing\":null}", object.toJson());
        Assert.assertEquals(object, sameObject);
        Assert.assertEquals(object.hashCode(), sameObject.hashCode());
    }

    private static void nullDistinctionAndEncapsulation() {
        JsonObject object = new JsonObject().putNull("present");
        Assert.assertNull(object.get("missing"), "Missing object key returns Java null");
        Assert.assertEquals(JsonNull.INSTANCE, object.get("present"));
        Assert.assertTrue(object.has("present"), "JSON null key remains present");
        Assert.assertThrows(NullPointerException.class,
                () -> new JsonObject().put("invalid", (JsonValue) null));

        Iterator<JsonValue> arrayIterator = new JsonArray().add(1).iterator();
        Assert.assertThrows(UnsupportedOperationException.class, arrayIterator::remove);
        Map.Entry<String, JsonValue> entry = object.entrySet().iterator().next();
        Assert.assertThrows(UnsupportedOperationException.class,
                () -> entry.setValue(new JsonString("changed")));
        Assert.assertThrows(UnsupportedOperationException.class,
                () -> object.keySet().remove("present"));
    }
}
