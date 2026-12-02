package com.minijson.exception;

/** Checked exception raised when a JSON value cannot map to a model. */
public class JsonMappingException extends JsonException {
    private static final long serialVersionUID = 1L;

    public JsonMappingException(String msg) {
        super(msg);
    }

    public JsonMappingException(String msg, Throwable cause) {
        super(msg, cause);
    }
}
