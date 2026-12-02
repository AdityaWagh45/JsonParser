package com.minijson.core;

/** Common base for mutable JSON arrays and objects. */
public abstract class JsonContainer extends JsonValue {
    protected JsonContainer() {}

    public abstract int size();

    /** Returns whether this container has no elements or members. */
    public final boolean isEmpty() {
        return this.size() == 0;
    }
}
