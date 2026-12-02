package com.minijson.mapper;

import com.minijson.core.JsonArray;
import com.minijson.core.JsonBoolean;
import com.minijson.core.JsonNumber;
import com.minijson.core.JsonObject;
import com.minijson.core.JsonString;
import com.minijson.core.JsonValue;
import com.minijson.exception.JsonMappingException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Shared type checks and field-path errors for JSON model adapters. */
public final class JsonMappingSupport {
    private JsonMappingSupport() {}

    public static JsonObject requireObject(JsonValue value, String path)
            throws JsonMappingException {
        Objects.requireNonNull(path, "Path must not be null");
        if (!(value instanceof JsonObject object)) {
            throw new JsonMappingException(path + ": expected a JSON object");
        }
        return object;
    }

    public static String requireString(JsonObject object, String key, String path)
            throws JsonMappingException {
        String fieldPath = fieldPath(object, key, path);
        JsonValue value = requireField(object, key, fieldPath);
        if (!(value instanceof JsonString string)) {
            throw new JsonMappingException(fieldPath + ": expected a string");
        }
        return string.getValue();
    }

    public static int requireInt(JsonObject object, String key, String path)
            throws JsonMappingException {
        String fieldPath = fieldPath(object, key, path);
        JsonValue value = requireField(object, key, fieldPath);
        if (!(value instanceof JsonNumber number)) {
            throw new JsonMappingException(fieldPath + ": expected an integer");
        }
        try {
            return number.intValueExact();
        } catch (ArithmeticException e) {
            throw new JsonMappingException(fieldPath + ": expected an integer", e);
        }
    }

    public static boolean requireBoolean(JsonObject object, String key, String path)
            throws JsonMappingException {
        String fieldPath = fieldPath(object, key, path);
        JsonValue value = requireField(object, key, fieldPath);
        if (!(value instanceof JsonBoolean bool)) {
            throw new JsonMappingException(fieldPath + ": expected a boolean");
        }
        return bool.getValue();
    }

    public static List<String> requireStringArray(JsonObject object, String key, String path)
            throws JsonMappingException {
        String fieldPath = fieldPath(object, key, path);
        JsonValue value = requireField(object, key, fieldPath);
        if (!(value instanceof JsonArray array)) {
            throw new JsonMappingException(fieldPath + ": expected an array of strings");
        }

        List<String> strings = new ArrayList<>(array.size());
        for (int i = 0; i < array.size(); i++) {
            JsonValue element = array.get(i);
            if (!(element instanceof JsonString string)) {
                throw new JsonMappingException(
                        fieldPath + "[" + i + "]: expected a string");
            }
            strings.add(string.getValue());
        }
        return strings;
    }

    private static String fieldPath(JsonObject object, String key, String path) {
        Objects.requireNonNull(object, "JsonObject must not be null");
        Objects.requireNonNull(key, "Key must not be null");
        Objects.requireNonNull(path, "Path must not be null");
        return path + "." + key;
    }

    private static JsonValue requireField(JsonObject object, String key, String fieldPath)
            throws JsonMappingException {
        if (!object.has(key)) {
            throw new JsonMappingException(fieldPath + ": missing");
        }
        return object.get(key);
    }
}
