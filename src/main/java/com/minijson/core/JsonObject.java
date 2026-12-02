package com.minijson.core;

import java.io.IOException;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import com.minijson.writer.JsonWriter;

/**
 * Mutable JSON object whose output preserves insertion order. Equality uses
 * map semantics and therefore ignores insertion order. Exposed collection
 * views are unmodifiable.
 */
public final class JsonObject extends JsonContainer implements Iterable<Map.Entry<String, JsonValue>> {
    private final Map<String, JsonValue> members;

    public JsonObject() {
        this.members = new LinkedHashMap<>();
    }

    public JsonObject(Map<String, ? extends JsonValue> members) {
        this();
        putAll(members);
    }

    public JsonObject put(String name, JsonValue value) {
        Objects.requireNonNull(name, "Name must not be null");
        members.put(name, Objects.requireNonNull(value, "JsonValue must not be null"));
        return this;
    }

    public JsonObject put(String name, String value) {
        return put(name, new JsonString(value));
    }

    public JsonObject put(String name, double value) {
        return put(name, new JsonNumber(value));
    }

    public JsonObject put(String name, long value) {
        return put(name, new JsonNumber(value));
    }

    public JsonObject put(String name, boolean value) {
        return put(name, JsonBoolean.of(value));
    }

    public JsonObject putNull(String name) {
        return put(name, JsonNull.INSTANCE);
    }

    public JsonObject putAll(Map<String, ? extends JsonValue> values) {
        values.entrySet().stream().forEach(e -> put(e.getKey(), e.getValue()));
        return this;
    }

    public JsonValue get(String name) {
        return members.get(Objects.requireNonNull(name, "Key must not be null"));
    }

    public boolean has(String name) {
        return members.containsKey(Objects.requireNonNull(name, "Key must not be null"));
    }

    public JsonValue remove(String name) {
        return members.remove(Objects.requireNonNull(name, "Key must not be null"));
    }

    public void clear() {
        members.clear();
    }

    public Set<String> keySet() {
        return Collections.unmodifiableSet(members.keySet());
    }

    public Set<Map.Entry<String, JsonValue>> entrySet() {
        return Collections.unmodifiableMap(members).entrySet();
    }

    @Override
    public int size() {
        return members.size();
    }

    @Override
    public JsonType getType() {
        return JsonType.OBJECT;
    }

    @Override
    public boolean equals(Object other) {
        if(this == other) return true;
        if(!(other instanceof JsonObject that)) return false;
        return this.members.equals(that.members);
    }

    @Override
    public int hashCode() {
        return members.hashCode();
    }

    @Override
    public void write(JsonWriter writer) throws IOException {
        writer.beginObject();
        for(Map.Entry<String, JsonValue> entry : members.entrySet()) {
            writer.name(entry.getKey());
            entry.getValue().write(writer);
        }
        writer.endObject();
    }

    @Override
    public Iterator<Map.Entry<String, JsonValue>> iterator() {
        return entrySet().iterator();
    }
}
