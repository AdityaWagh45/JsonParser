package com.minijson.core;

import java.io.IOException;

import com.minijson.writer.JsonWriter;

/**
 * Immutable JSON boolean with shared {@link #TRUE} and {@link #FALSE} values;
 * equality is based on the boolean value.
 */
public final class JsonBoolean extends JsonPrimitive {
    public static final JsonBoolean TRUE = new JsonBoolean(true);
    public static final JsonBoolean FALSE = new JsonBoolean(false);
    private final boolean value;

    private JsonBoolean(boolean value) {
        super(JsonType.BOOLEAN);
        this.value = value;
    }

    @Override
    public void write(JsonWriter writer) throws IOException {
        writer.value(value);
    }

    @Override
    public boolean equals(Object other) {
        if(this == other) return true;
        if(!(other instanceof JsonBoolean that)) return false;
        return this.value == that.value;
    }

    @Override
    public int hashCode() {
        return Boolean.hashCode(value);
    }

    public static JsonBoolean of(boolean value) {
        return value ? TRUE : FALSE;
    }

    public boolean getValue() {
        return value;
    }
}
