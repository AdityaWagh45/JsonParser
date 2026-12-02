package com.minijson.config;

import com.minijson.adapter.AppConfigAdapter;
import com.minijson.core.JsonValue;
import com.minijson.exception.JsonException;
import com.minijson.exception.JsonMappingException;
import com.minijson.io.JsonIO;
import com.minijson.mapper.JsonMapper;
import com.minijson.model.AppConfig;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

/** Loads and saves {@link AppConfig} values using a JSON file and adapter. */
public final class ConfigService {
    private final Path path;
    private final JsonMapper mapper;

    /** Creates a service bound to a config path and registers its model adapter. */
    public ConfigService(Path path) {
        this.path = Objects.requireNonNull(path, "Path must not be null");
        this.mapper = new JsonMapper();
        this.mapper.register(AppConfig.class, new AppConfigAdapter());
    }

    /** Returns the path managed by this service. */
    public Path getPath() {
        return path;
    }

    /** Loads and maps the configured file, preserving parse, file and mapping errors. */
    public AppConfig load() throws JsonException {
        JsonValue json = JsonIO.read(path);
        return mapper.fromJson(json, AppConfig.class);
    }

    /** Saves the configuration as pretty UTF-8 JSON. */
    public void save(AppConfig config) throws JsonException {
        if (config == null) {
            throw new JsonMappingException("config: value must not be null");
        }
        JsonValue json = mapper.toJson(config);
        JsonIO.write(json, path, true);
    }

    /** Returns the default only when the file is absent; other errors propagate. */
    public AppConfig loadOrDefault() throws JsonException {
        if (!Files.exists(path)) {
            return AppConfig.defaultConfig();
        }
        return load();
    }
}
