package com.minijson.core;

import java.util.Objects;

/** Base class for scalar JSON values and their shared type identifier. */
public abstract class JsonPrimitive extends JsonValue {
    private final JsonType type;

    protected JsonPrimitive(JsonType type) {
        Objects.requireNonNull(type, "JsonType must not be null");
        if(!type.isPrimitive()) {
            throw new IllegalArgumentException("Not a Primitive JsonType : " + type);
        }
        this.type = type;
    }

    @Override
    public final JsonType getType() {
        return this.type;
    }
}
