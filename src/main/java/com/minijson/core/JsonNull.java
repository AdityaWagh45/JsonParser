package com.minijson.core;

import java.io.IOException;

import com.minijson.writer.JsonWriter;

/** The singleton value representing JSON {@code null}; all {@code JsonNull} values compare equal. */
public final class JsonNull extends JsonPrimitive {
    public static final JsonNull INSTANCE = new JsonNull();

    private JsonNull() {
        super(JsonType.NULL);
    }

    @Override
    public void write(JsonWriter writer) throws IOException {
        writer.nullValue();
    }

    @Override
    public boolean equals(Object other) {
        return (other instanceof JsonNull);
    }

    @Override
    public int hashCode() {
        return 0;
    }

}
