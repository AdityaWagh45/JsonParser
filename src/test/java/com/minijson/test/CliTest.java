package com.minijson.test;

import com.minijson.app.Main;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class CliTest {
    private CliTest() {}

    public static void runAll() throws Exception {
        runsCommandsAndReportsStatuses();
    }

    private static void runsCommandsAndReportsStatuses() throws Exception {
        Result help = run("help");
        Assert.assertEquals(0, help.status);
        Assert.assertTrue(help.stdout.contains("Usage:"), "help should print usage");

        Result demo = run("demo");
        Assert.assertEquals(0, demo.status);
        Assert.assertTrue(demo.stdout.contains("\"name\": \"Ada Lovelace\""),
                "demo should print the mapped person");
        Assert.assertTrue(demo.stdout.contains("Round-trip equal: true"),
                "demo should prove mapping round-trip");

        Result validate = run("validate", "data/config.json");
        Assert.assertEquals(0, validate.status);
        Assert.assertTrue(validate.stdout.contains("Valid JSON: OBJECT"),
                "validate should report root type");

        Result pretty = run("pretty", "data/config.json");
        Assert.assertEquals(0, pretty.status);
        Assert.assertTrue(pretty.stdout.contains("\n  \"theme\": \"dark\""),
                "pretty should indent JSON");

        Result compact = run("compact", "data/config.json");
        Assert.assertEquals(0, compact.status);
        Assert.assertTrue(compact.stdout.contains("{\"theme\":\"dark\""),
                "compact should emit compact JSON");

        Assert.assertEquals(0, run("load-config").status);
        Assert.assertEquals(0, run().status);
        Assert.assertEquals(2, run("pretty").status);
        Assert.assertEquals(2, run("unknown").status);

        Result invalid = run("validate", "data/invalid-trailing-comma.json");
        Assert.assertEquals(1, invalid.status);
        Assert.assertTrue(invalid.stderr.contains("JSON error:"),
                "invalid JSON should report a clean error");
        Assert.assertFalse(invalid.stderr.contains("Exception in thread"),
                "invalid input should not print a stack trace");

        Result missing = run("validate", "data/does-not-exist.json");
        Assert.assertEquals(1, missing.status);
        Assert.assertTrue(missing.stderr.contains("JSON error:"),
                "missing files should report a clean error");

        Path directory = Files.createTempDirectory("minijson-cli-test-");
        Path output = directory.resolve("config.json");
        try {
            Result saved = run("save-config", output.toString());
            Assert.assertEquals(0, saved.status);
            Assert.assertTrue(Files.exists(output), "save-config should create its output");
            Result loaded = run("load-config", output.toString());
            Assert.assertEquals(0, loaded.status);
            Assert.assertTrue(loaded.stdout.contains("theme=light")
                            && loaded.stdout.contains("fontSize=14")
                            && loaded.stdout.contains("autoSave=true"),
                    "saved config should load with default values");
        } finally {
            Files.deleteIfExists(output);
            Files.deleteIfExists(directory);
        }
    }

    private static Result run(String... args) throws Exception {
        PrintStream originalOut = System.out;
        PrintStream originalErr = System.err;
        ByteArrayOutputStream stdout = new ByteArrayOutputStream();
        ByteArrayOutputStream stderr = new ByteArrayOutputStream();
        int status;
        try (PrintStream capturedOut = new PrintStream(stdout, true, StandardCharsets.UTF_8);
             PrintStream capturedErr = new PrintStream(stderr, true, StandardCharsets.UTF_8)) {
            System.setOut(capturedOut);
            System.setErr(capturedErr);
            status = Main.run(args);
        } finally {
            System.setOut(originalOut);
            System.setErr(originalErr);
        }
        return new Result(status,
                stdout.toString(StandardCharsets.UTF_8),
                stderr.toString(StandardCharsets.UTF_8));
    }

    private static final class Result {
        private final int status;
        private final String stdout;
        private final String stderr;

        private Result(int status, String stdout, String stderr) {
            this.status = status;
            this.stdout = stdout;
            this.stderr = stderr;
        }
    }
}
