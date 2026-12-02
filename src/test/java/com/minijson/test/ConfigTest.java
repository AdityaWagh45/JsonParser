package com.minijson.test;

import com.minijson.adapter.AppConfigAdapter;
import com.minijson.config.ConfigService;
import com.minijson.core.JsonArray;
import com.minijson.core.JsonObject;
import com.minijson.core.JsonString;
import com.minijson.core.JsonValue;
import com.minijson.exception.JsonMappingException;
import com.minijson.model.AppConfig;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class ConfigTest {
    private ConfigTest() {}

    public static void runAll() throws Exception {
        mapsAndValidatesConfig();
        configServiceReadsWritesAndDefaults();
    }

    private static void mapsAndValidatesConfig() throws Exception {
        AppConfig config = new AppConfig("dark", 14, true, List.of("notes.txt", "todo.md"));
        AppConfigAdapter adapter = new AppConfigAdapter();
        JsonValue json = adapter.toJson(config);
        Assert.assertEquals(config, adapter.fromJson(json));
        Assert.assertEquals("dark",
                ((JsonString) ((JsonObject) json).get("theme")).getValue());

        List<String> files = new ArrayList<>(List.of("one.json"));
        AppConfig immutable = new AppConfig("light", 12, false, files);
        files.add("two.json");
        Assert.assertEquals(List.of("one.json"), immutable.getRecentFiles());
        Assert.assertThrows(UnsupportedOperationException.class,
                () -> immutable.getRecentFiles().add("three.json"));

        Assert.assertThrows(IllegalArgumentException.class,
                () -> new AppConfig(" ", 14, true, List.of()));
        Assert.assertThrows(IllegalArgumentException.class,
                () -> new AppConfig("dark", 201, true, List.of()));
        Assert.assertThrows(JsonMappingException.class,
                () -> adapter.fromJson(new JsonObject()
                        .put("theme", "dark")
                        .put("fontSize", 201)
                        .put("autoSave", true)
                        .put("recentFiles", new JsonArray().add("notes.txt"))));
    }

    private static void configServiceReadsWritesAndDefaults() throws Exception {
        ConfigService fixtureService = new ConfigService(Path.of("data", "config.json"));
        AppConfig fixture = fixtureService.load();
        Assert.assertEquals("dark", fixture.getTheme());
        Assert.assertEquals(List.of("notes.txt", "todo.md"), fixture.getRecentFiles());

        Path directory = Files.createTempDirectory("minijson-config-test-");
        Path configPath = directory.resolve("nested").resolve("config.json");
        try {
            Files.createDirectories(configPath.getParent());
            ConfigService service = new ConfigService(configPath);
            AppConfig expected = new AppConfig("light", 18, false, List.of("draft.json"));
            service.save(expected);
            Assert.assertEquals(expected, service.load());
            Assert.assertEquals(configPath, service.getPath());
            Assert.assertTrue(Files.readString(configPath, StandardCharsets.UTF_8)
                    .contains("\n"), "Saved config should be pretty printed");

            Path missing = directory.resolve("missing.json");
            Assert.assertEquals(AppConfig.defaultConfig(),
                    new ConfigService(missing).loadOrDefault());

            Files.writeString(missing, "{\"theme\":\"dark\"}", StandardCharsets.UTF_8);
            Assert.assertThrows(com.minijson.exception.JsonException.class,
                    () -> new ConfigService(missing).loadOrDefault());
        } finally {
            Files.deleteIfExists(configPath);
            Files.deleteIfExists(configPath.getParent());
            Files.deleteIfExists(directory.resolve("missing.json"));
            Files.deleteIfExists(directory);
        }
    }
}
