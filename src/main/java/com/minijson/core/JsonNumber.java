package com.minijson.core;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Objects;

import com.minijson.writer.JsonWriter;

/**
 * Immutable JSON number backed by {@link BigDecimal}; equality ignores scale.
 */
public final class JsonNumber extends JsonPrimitive implements Comparable<JsonNumber> {
    private final BigDecimal value;

    public JsonNumber(BigDecimal value) {
        super(JsonType.NUMBER);
        Objects.requireNonNull(value, "Number must not be null");
        this.value = value;
    }

    public JsonNumber(long value) {
        this(BigDecimal.valueOf(value));
    }

    public JsonNumber(int value) {
        this((long)value);
    }

    public JsonNumber(double value) {
        this(fromDouble(value));
    }

    public JsonNumber(String value) {
        this(new BigDecimal(Objects.requireNonNull(value, "Number String requires non null value")));
    }

    @Override
    public void write(JsonWriter writer) throws IOException{
        writer.value(value);
    }

    @Override
    public int compareTo(JsonNumber other) {
        Objects.requireNonNull(other, "Number Must not be null");
        return this.value.compareTo(other.value);
    }

    @Override
    public boolean equals(Object other) {
        if(this == other) return true;
        if(!(other instanceof JsonNumber that)) return false;
        return this.value.compareTo(that.value) == 0;
    }

    @Override
    public int hashCode() {
        if(this.value.signum() == 0)
            return 0;
        return this.value.stripTrailingZeros().hashCode();
    }

    public BigDecimal getValue() {
        return value;
    }

    /** Converts to an {@code int}, rejecting fractions and overflow. */
    public int intValueExact() {
        return value.intValueExact();
    }

    public double doubleValue() {
        return value.doubleValue();
    }

    /** Converts to a {@code long}, rejecting fractions and overflow. */
    public long longValueExact() {
        return value.longValueExact();
    }

    public boolean isIntegral() {
        return value.stripTrailingZeros().scale() <= 0;
    }

    private static BigDecimal fromDouble(double d) {
        if(Double.isNaN(d) || Double.isInfinite(d))
            throw new IllegalArgumentException("JSON number cannot be NaN or Infinite");
        return BigDecimal.valueOf(d);
    }
}
