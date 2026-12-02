package com.minijson.writer;

import java.io.IOException;
import java.io.Writer;
import java.math.BigDecimal;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;

/**
 * Writes compact or indented JSON to a caller-owned writer.
 *
 * <p>This class flushes only when requested and never closes the underlying
 * {@link Writer}.</p>
 */
public class JsonWriter {
    private final Writer out;
    private final boolean pretty;
    private final int indentSize;
    private final Deque<Context> stack = new ArrayDeque<>();
    private boolean afterName, rootWritten;
    private int depth;


    public JsonWriter(Writer out) {
        this(out, false, 2);
    }

    public JsonWriter(Writer out, boolean pretty) {
        this(out, pretty, 2);
    }

    public JsonWriter(Writer out, boolean pretty, int indentSize) {
        this.out = Objects.requireNonNull(out, "Writer must not be null!");
        if (indentSize < 0) {
            throw new IllegalArgumentException("Indent size must not be negative");
        }
        this.pretty = pretty;
        this.indentSize = indentSize;
    }

    /** Begins an object value. */
    public void beginObject() throws IOException {
        beforeValue();
        out.write('{');
        stack.push(new Context(true));
        depth++;
    }

    /** Ends the current object, rejecting an unfinished member name. */
    public void endObject() throws IOException {
        if (stack.isEmpty() || !stack.peek().object) {
            throw new IllegalStateException("Not inside a JSON object");
        }
        if (afterName) {
            throw new IllegalStateException("Cannot end object while expecting a value for a name");
        }
        Context context = stack.peek();
        if (pretty && !context.first) {
            newlineAndIndent(depth - 1);
        }
        stack.pop();
        depth--;
        out.write('}');
    }

    /** Begins an array value. */
    public void beginArray() throws IOException {
        beforeValue();
        out.write('[');
        stack.push(new Context(false));
        depth++;
    }

    /** Ends the current array. */
    public void endArray() throws IOException {
        if (stack.isEmpty() || stack.peek().object) {
            throw new IllegalStateException("Not inside a JSON array");
        }
        Context context = stack.peek();
        if (pretty && !context.first) {
            newlineAndIndent(depth - 1);
        }
        stack.pop();
        depth--;
        out.write(']');
    }

    public void name(String name) throws IOException {
        Objects.requireNonNull(name, "Name must not be null");
        if (stack.isEmpty() || !stack.peek().object) {
            throw new IllegalStateException("Name is only allowed inside a JSON object");
        }
        if (afterName) {
            throw new IllegalStateException("A name was already written; expecting a value");
        }

        Context top = stack.peek();
        if (!top.first) {
            out.write(',');
        }
        if (pretty) {
            newlineAndIndent(depth);
        }
        top.first = false;

        out.write('"');
        writeEscaped(name);
        out.write('"');
        out.write(':');
        if (pretty) {
            out.write(' ');
        }
        afterName = true;
    }

    public void value(String value) throws IOException {
        value = Objects.requireNonNull(value, "value must not be null!");
        beforeValue();
        out.write('\"');
        writeEscaped(value);
        out.write('\"');
    }

    public void value(BigDecimal value) throws IOException {
        value = Objects.requireNonNull(value, "value must not be null!");
        beforeValue();
        out.write(value.toPlainString());
    }

    public void value(long value) throws IOException {
        beforeValue();
        out.write(Long.toString(value));
    }

    public void value(double value) throws IOException {
        if(Double.isNaN(value) || Double.isInfinite(value))
            throw new IllegalArgumentException();
        beforeValue();
        out.write(BigDecimal.valueOf(value).toPlainString());
    }

    public void value(boolean value) throws IOException {
        beforeValue();
        out.write(Boolean.toString(value));
    }

    public void nullValue() throws IOException {
        beforeValue();
        out.write("null");
    }

    public void flush() throws IOException{
        out.flush();
    }

    private void beforeValue() throws IOException {
        if (stack.isEmpty()) {
            if (rootWritten) {
                throw new IllegalStateException("Cannot write multiple root JSON values");
            }
            rootWritten = true;
            return;
        }
        if (afterName) {
            afterName = false;
            return;
        }

        Context top = stack.peek();
        if (top.object) {
            throw new IllegalStateException("Object value must be preceded by a name");
        }
        if (!top.first) {
            out.write(',');
        }
        if (pretty) {
            newlineAndIndent(depth);
        }
        top.first = false;
    }

    private void newlineAndIndent(int level) throws IOException {
        if (!pretty) {
            return;
        }
        out.write('\n');
        for (int i = 0; i < level; i++) {
            for (int j = 0; j < indentSize; j++) {
                out.write(' ');
            }
        }
    }

    private void writeEscaped(String text) throws IOException {
        for(int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            switch(ch) {
                case '"' -> out.write("\\\"");
                case '\\' -> out.write("\\\\");
                case '\b' -> out.write("\\b");
                case '\f' -> out.write("\\f");
                case '\n' -> out.write("\\n");
                case '\r' -> out.write("\\r");
                case '\t' -> out.write("\\t");
                default -> {
                    if(ch < 0x20) {
                        out.write(String.format("\\u%04x", (int) ch));
                    } else {
                        out.write(ch);
                    }
                }
            }
        }
    }

    private static final class Context {
        private final boolean object;
        private boolean first = true;

        private Context(boolean object) {
            this.object = object;
        }
    }
}
