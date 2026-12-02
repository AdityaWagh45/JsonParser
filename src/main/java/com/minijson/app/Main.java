package com.minijson.app;

import com.minijson.adapter.AddressAdapter;
import com.minijson.adapter.PersonAdapter;
import com.minijson.config.ConfigService;
import com.minijson.core.JsonContainer;
import com.minijson.core.JsonValue;
import com.minijson.exception.JsonException;
import com.minijson.exception.JsonFileException;
import com.minijson.exception.JsonMappingException;
import com.minijson.exception.JsonParseException;
import com.minijson.io.JsonIO;
import com.minijson.mapper.JsonMapper;
import com.minijson.model.Address;
import com.minijson.model.AppConfig;
import com.minijson.model.Person;
import java.nio.file.Path;
import java.util.List;

/**
 * Command-line entry point for {@code help}, {@code demo}, {@code validate},
 * {@code pretty}, {@code compact}, {@code load-config}, and {@code save-config}.
 */
public final class Main {
    private static final Path DEFAULT_CONFIG = Path.of("data", "config.json");

    private Main() {}

    public static void main(String[] args) {
        System.exit(run(args));
    }

    /** Executes one CLI command and returns its process exit code. */
    public static int run(String[] args) {
        try {
            if (args == null) {
                System.err.println("Unexpected error: arguments must not be null");
                return 1;
            }
            if (args.length == 0) {
                printUsage();
                return 0;
            }

            switch (args[0]) {
                case "help":
                    if (args.length != 1) return usageError();
                    printUsage();
                    return 0;
                case "demo":
                    if (args.length != 1) return usageError();
                    return runDemo();
                case "validate":
                case "pretty":
                case "compact":
                    return runJsonCommand(args);
                case "load-config":
                    return runLoadConfig(args);
                case "save-config":
                    return runSaveConfig(args);
                default:
                    return usageError();
            }
        } catch (JsonException e) {
            System.err.println("JSON error: " + e.getMessage());
            return 1;
        } catch (RuntimeException e) {
            System.err.println("Unexpected error: " + e.getMessage());
            return 1;
        } finally {
            System.out.flush();
            System.err.flush();
        }
    }

    private static int runJsonCommand(String[] args) {
        if (args.length != 2) {
            return usageError();
        }
        try {
            JsonValue value = JsonIO.read(Path.of(args[1]));
            switch (args[0]) {
                case "validate":
                    System.out.println("Valid JSON: " + value.getType());
                    if (value instanceof JsonContainer container) {
                        System.out.println("Size: " + container.size());
                    }
                    break;
                case "pretty":
                    System.out.println(value.toPrettyJson());
                    break;
                case "compact":
                    System.out.println(value.toJson());
                    break;
                default:
                    return usageError();
            }
            return 0;
        } catch (JsonFileException | JsonParseException e) {
            System.err.println("JSON error: " + e.getMessage());
            return 1;
        }
    }

    private static int runLoadConfig(String[] args) {
        if (args.length < 1 || args.length > 2) {
            return usageError();
        }
        Path path = args.length == 2 ? Path.of(args[1]) : DEFAULT_CONFIG;
        try {
            AppConfig config = new ConfigService(path).load();
            printConfig(config);
            return 0;
        } catch (JsonException e) {
            System.err.println("Config error: " + e.getMessage());
            return 1;
        }
    }

    private static int runSaveConfig(String[] args) {
        if (args.length < 1 || args.length > 2) {
            return usageError();
        }
        Path path = args.length == 2 ? Path.of(args[1]) : DEFAULT_CONFIG;
        try {
            new ConfigService(path).save(AppConfig.defaultConfig());
            System.out.println("Saved config: " + path);
            return 0;
        } catch (JsonException e) {
            System.err.println("Config error: " + e.getMessage());
            return 1;
        }
    }

    private static int runDemo() throws JsonMappingException {
        AddressAdapter addressAdapter = new AddressAdapter();
        JsonMapper mapper = new JsonMapper();
        mapper.register(Address.class, addressAdapter);
        mapper.register(Person.class, new PersonAdapter(addressAdapter));

        Person person = new Person(
                "Ada Lovelace",
                36,
                "ada@example.com",
                new Address("12 Analytical Engine Way", "London", "N1"),
                List.of("mathematics", "programming"));
        JsonValue json = mapper.toJson(person);
        System.out.println(json.toPrettyJson());
        Person copy = mapper.fromJson(json, Person.class);
        System.out.println("Round-trip equal: " + person.equals(copy));
        return 0;
    }

    private static void printConfig(AppConfig config) {
        System.out.println("theme=" + config.getTheme());
        System.out.println("fontSize=" + config.getFontSize());
        System.out.println("autoSave=" + config.isAutoSave());
        System.out.println("recentFiles=" + config.getRecentFiles());
    }

    private static int usageError() {
        printUsage();
        return 2;
    }

    private static void printUsage() {
        System.out.println("Usage: minijson <command> [arguments]");
        System.out.println("Commands:");
        System.out.println("  help");
        System.out.println("  demo");
        System.out.println("  validate <file>");
        System.out.println("  pretty <file>");
        System.out.println("  compact <file>");
        System.out.println("  load-config [file]");
        System.out.println("  save-config [file]");
    }
}
