package com.minijson.mapper;

import com.minijson.core.JsonValue;
import com.minijson.exception.JsonMappingException;

/** Converts values of one Java type to and from the JSON value tree. */
public interface JsonAdapter<T> {
    /** Converts a non-null model value into the JSON value tree. */
    JsonValue toJson(T value) throws JsonMappingException;

    /** Validates and converts a JSON value into the model type. */
    T fromJson(JsonValue json) throws JsonMappingException;
}
