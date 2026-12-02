package com.minijson.exception;

/** Checked exception for JSON file I/O failures. */
public class JsonFileException extends JsonException {
    private static final long serialVersionUID = 1L;

    public JsonFileException(String msg) {
        super(msg);
    }

    public JsonFileException(String msg, Throwable cause) {
        super(msg, cause);
    }
}
