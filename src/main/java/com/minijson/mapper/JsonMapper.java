package com.minijson.mapper;

import com.minijson.core.JsonArray;
import com.minijson.core.JsonNull;
import com.minijson.core.JsonValue;
import com.minijson.exception.JsonMappingException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Registry-based generic mapper. Adapter lookup is by exact class; callers
 * provide a class token when deserializing because generic types are erased.
 */
public final class JsonMapper {
    private final Map<Class<?>, JsonAdapter<?>> adapters = new HashMap<>();

    /** Registers or replaces the adapter for an exact Java class. */
    public <T> void register(Class<T> type, JsonAdapter<T> adapter) {
        Objects.requireNonNull(type, "Type must not be null");
        Objects.requireNonNull(adapter, "Adapter must not be null");
        adapters.put(type, adapter);
    }

    /** Converts a registered model to JSON; Java {@code null} maps to JSON null. */
    public <T> JsonValue toJson(T value) throws JsonMappingException {
        if (value == null) {
            return JsonNull.INSTANCE;
        }
        return this.<T>adapterFor(value.getClass()).toJson(value);
    }

    /** Converts JSON to the requested registered type. */
    public <T> T fromJson(JsonValue json, Class<T> type) throws JsonMappingException {
        Objects.requireNonNull(json, "JsonValue must not be null");
        Objects.requireNonNull(type, "Type must not be null");
        return this.<T>adapterFor(type).fromJson(json);
    }

    /** Converts each item in an iterable into a JSON array element. */
    public <T> JsonArray toJsonArray(Iterable<? extends T> values, Class<T> type)
            throws JsonMappingException {
        Objects.requireNonNull(values, "Values must not be null");
        Objects.requireNonNull(type, "Type must not be null");

        JsonArray array = new JsonArray();
        for (T value : values) {
            array.add(toJson(value));
        }
        return array;
    }

    /** Converts a JSON array into a list of the requested registered type. */
    public <T> List<T> fromJsonArray(JsonValue json, Class<T> type)
            throws JsonMappingException {
        Objects.requireNonNull(json, "JsonValue must not be null");
        Objects.requireNonNull(type, "Type must not be null");
        if (!(json instanceof JsonArray array)) {
            throw new JsonMappingException("Expected a JSON array");
        }

        List<T> values = new ArrayList<>(array.size());
        for (JsonValue value : array) {
            values.add(fromJson(value, type));
        }
        return values;
    }

    /** Returns whether the exact class has a registered adapter. */
    public boolean hasAdapter(Class<?> type) {
        Objects.requireNonNull(type, "Type must not be null");
        return adapters.containsKey(type);
    }

    private <T> JsonAdapter<T> adapterFor(Class<?> type) throws JsonMappingException {
        JsonAdapter<?> adapter = adapters.get(type);
        if (adapter == null) {
            throw new JsonMappingException("No adapter registered for " + type.getName());
        }

        // register() stores each adapter under its matching Class<T> token; the registry cannot retain T after erasure.
        @SuppressWarnings("unchecked")
        JsonAdapter<T> typedAdapter = (JsonAdapter<T>) adapter;
        return typedAdapter;
    }
}
