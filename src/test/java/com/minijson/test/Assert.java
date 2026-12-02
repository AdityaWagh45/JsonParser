package com.minijson.test;

import java.util.Objects;

public final class Assert {
    private Assert() {}

    public static void assertEquals(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            fail("Expected <" + expected + "> but was <" + actual + ">");
        }
    }

    public static void assertTrue(boolean condition, String message) {
        if (!condition) {
            fail(message);
        }
    }

    public static void assertFalse(boolean condition, String message) {
        assertTrue(!condition, message);
    }

    public static void assertNull(Object value, String message) {
        assertTrue(value == null, message + "; expected null but was " + value);
    }

    public static void assertNotNull(Object value, String message) {
        assertTrue(value != null, message + "; expected a non-null value");
    }

    public static void fail(String message) {
        throw new AssertionError(message);
    }

    public static <T extends Throwable> T assertThrows(
            Class<T> expectedType, ThrowingRunnable action) {
        Objects.requireNonNull(expectedType, "Expected exception type must not be null");
        Objects.requireNonNull(action, "Action must not be null");
        try {
            action.run();
        } catch (Throwable thrown) {
            if (expectedType.isInstance(thrown)) {
                return expectedType.cast(thrown);
            }
            fail("Expected " + expectedType.getName() + " but caught "
                    + thrown.getClass().getName());
        }
        fail("Expected " + expectedType.getName() + " but no exception was thrown");
        return null;
    }

    @FunctionalInterface
    public interface ThrowingRunnable {
        void run() throws Exception;
    }
}
