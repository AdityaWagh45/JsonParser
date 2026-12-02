package com.minijson.test;

public final class TestRunner {
    private static int passed;
    private static int failed;

    private TestRunner() {}

    public static void main(String[] args) {
        passed = 0;
        failed = 0;
        run("core", CoreTest::runAll);
        run("writer", WriterTest::runAll);
        run("parser", ParserTest::runAll);
        run("io", IoTest::runAll);
        run("mapper", MapperTest::runAll);
        run("config", ConfigTest::runAll);
        run("cli", CliTest::runAll);

        System.out.printf("%n%d passed, %d failed%n", passed, failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void run(String name, TestSuite suite) {
        try {
            suite.run();
            passed++;
            System.out.println("PASS " + name);
        } catch (Throwable failure) {
            failed++;
            System.out.println("FAIL " + name + ": " + failure);
            failure.printStackTrace(System.out);
        }
    }

    @FunctionalInterface
    private interface TestSuite {
        void run() throws Exception;
    }
}
