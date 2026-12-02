package com.minijson.exception;

/** Checked base class for parse, mapping and file errors. */
public abstract class JsonException extends Exception {
    private static final long serialVersionUID = 1L;

    protected JsonException(String msg) {
        super(msg);
    }

    protected JsonException(String msg, Throwable cause) {
        super(msg, cause);
    }
}
