package com.minijson.core;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

import com.minijson.writer.JsonWriter;

/**
 * Mutable, ordered JSON array. Equality compares elements in order. Its
 * iterator is unmodifiable; use array methods to change elements.
 */
public final class JsonArray extends JsonContainer implements Iterable<JsonValue> {
    private final List<JsonValue> values;

    public JsonArray() {
        this.values = new ArrayList<>();
    }

    public JsonArray(Collection<? extends JsonValue> values) {
        this();
        addAll(values);
    }

    public JsonArray add(JsonValue value) {
        values.add(Objects.requireNonNull(value, "JsonValue must not be null"));
        return this;
    }

    public JsonArray add(String value) {
        return add(new JsonString(value));
    }

    public JsonArray add(long value) {
        return add(new JsonNumber(value));
    }

    public JsonArray add(double value) {
        return add(new JsonNumber(value));
    }

    public JsonArray add(boolean value) {
        return add(JsonBoolean.of(value));
    }

    public JsonArray addNull() {
        return add(JsonNull.INSTANCE);
    }

    public JsonArray addAll(Collection<? extends JsonValue> values) {
        Objects.requireNonNull(values, "Collection must not be null");
        values.stream().forEach(this::add);
        return this;
    }

    public JsonValue get(int index) {
        return values.get(index);
    }

    public JsonValue set(int index, JsonValue value) {
        return values.set(index, Objects.requireNonNull(value, "JsonValue must not be null"));
    }

    public JsonValue remove(int index) {
        return values.remove(index);
    }

    public void clear() {
        values.clear();
    }

    @Override
    public int size() {
        return values.size();
    }

    @Override
    public JsonType getType() {
        return JsonType.ARRAY;
    }

    @Override
    public Iterator<JsonValue> iterator() {
        return Collections.unmodifiableList(values).iterator();
    }

    @Override
    public void write(JsonWriter writer) throws IOException {
        writer.beginArray();
        for(JsonValue value : values) {
            value.write(writer);
        }
        writer.endArray();
    }

    @Override
    public boolean equals(Object other) {
        if(this == other) return true;
        if(!(other instanceof JsonArray that)) return false;
        return this.values.equals(that.values);
    }

    @Override
    public int hashCode() {
        return values.hashCode();
    }
}
