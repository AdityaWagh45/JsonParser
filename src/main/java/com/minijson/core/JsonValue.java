package com.minijson.core;

import java.io.IOException;
import java.io.StringWriter;
import java.io.UncheckedIOException;

import com.minijson.writer.JsonWriter;

/**
 * Base type for every JSON value.
 *
 * <p>Subclasses write themselves through {@link JsonWriter}; equality is
 * value-based and must be implemented by each concrete value type.</p>
 */
public abstract class JsonValue {
    protected JsonValue() {}

    public abstract JsonType getType();
    public abstract void write(JsonWriter writer) throws IOException;
    @Override
    public abstract boolean equals(Object other);

    @Override
    public abstract int hashCode();

    /** Serializes this value as compact JSON. */
    public final String toJson() {
        StringWriter buffer = new StringWriter();
        JsonWriter writer = new JsonWriter(buffer);
        try {
            this.write(writer);
            writer.flush();
        } catch(IOException ex) {
            throw new UncheckedIOException("Failed to Serialize JSON value!", ex);
        }
        return buffer.toString();
    }

    /** Serializes this value as JSON with two-space indentation. */
    public final String toPrettyJson() {
        StringWriter buffer = new StringWriter();
        JsonWriter writer = new JsonWriter(buffer, true, 2);
        try {
            this.write(writer);
            writer.flush();
        } catch(IOException ex) {
            throw new UncheckedIOException("Failed to Serialize JSON value!", ex);
        }
        return buffer.toString();
    }

    @Override
    public final String toString() {
        return toJson();
    }
}