package com.minijson.core;

import java.io.IOException;
import java.util.Objects;

import com.minijson.writer.JsonWriter;

/** Immutable JSON string value with equality based on its decoded contents. */
public final class JsonString extends JsonPrimitive {
    private final String value;

    public JsonString(String value) {
        super(JsonType.STRING);
        this.value = Objects.requireNonNull(value, "String value must not be null");
    }

    @Override
    public void write(JsonWriter writer) throws IOException {
        writer.value(value);
    }

    @Override
    public boolean equals(Object other) {
        if(this == other) return true;
        if(!(other instanceof JsonString that)) return false;
        return this.value.equals(that.value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }

    /** Returns the decoded Java string. */
    public String getValue() {
        return value;
    }

}
