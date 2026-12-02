package com.minijson.core;

/** The six JSON value categories supported by MiniJSON. */
public enum JsonType {
    OBJECT, ARRAY, STRING, NUMBER, BOOLEAN, NULL;

    public boolean isPrimitive() {
        return this != OBJECT && this != ARRAY;
    }
}