package com.minijson.adapter;

import com.minijson.core.JsonArray;
import com.minijson.core.JsonObject;
import com.minijson.core.JsonValue;
import com.minijson.exception.JsonMappingException;
import com.minijson.mapper.JsonAdapter;
import com.minijson.mapper.JsonMappingSupport;
import com.minijson.model.AppConfig;
import java.util.List;
import java.util.Objects;

/** Maps validated {@link AppConfig} instances to and from JSON objects. */
public final class AppConfigAdapter implements JsonAdapter<AppConfig> {
    @Override
    public JsonValue toJson(AppConfig value) throws JsonMappingException {
        Objects.requireNonNull(value, "AppConfig must not be null");
        JsonArray recentFiles = new JsonArray();
        for (String file : value.getRecentFiles()) {
            recentFiles.add(file);
        }
        return new JsonObject()
                .put("theme", value.getTheme())
                .put("fontSize", value.getFontSize())
                .put("autoSave", value.isAutoSave())
                .put("recentFiles", recentFiles);
    }

    @Override
    public AppConfig fromJson(JsonValue json) throws JsonMappingException {
        JsonObject object = JsonMappingSupport.requireObject(json, "config");
        String theme = JsonMappingSupport.requireString(object, "theme", "config");
        int fontSize = JsonMappingSupport.requireInt(object, "fontSize", "config");
        boolean autoSave = JsonMappingSupport.requireBoolean(object, "autoSave", "config");
        List<String> recentFiles = JsonMappingSupport.requireStringArray(
                object, "recentFiles", "config");

        if (theme.isBlank()) {
            throw new JsonMappingException("config.theme: must not be blank");
        }
        if (fontSize < 1 || fontSize > 200) {
            throw new JsonMappingException("config.fontSize: must be between 1 and 200");
        }
        try {
            return new AppConfig(theme, fontSize, autoSave, recentFiles);
        } catch (IllegalArgumentException e) {
            throw new JsonMappingException("config: invalid configuration: " + e.getMessage(), e);
        }
    }
}
