package com.minijson.model;

import java.util.Objects;

/** Immutable postal address whose text fields are non-null and non-blank. */
public final class Address {
    private final String street;
    private final String city;
    private final String zip;

    public Address(String street, String city, String zip) {
        this.street = requireText(street, "street");
        this.city = requireText(city, "city");
        this.zip = requireText(zip, "zip");
    }

    public String getStreet() {
        return street;
    }

    public String getCity() {
        return city;
    }

    public String getZip() {
        return zip;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof Address that)) return false;
        return street.equals(that.street)
                && city.equals(that.city)
                && zip.equals(that.zip);
    }

    @Override
    public int hashCode() {
        return Objects.hash(street, city, zip);
    }

    @Override
    public String toString() {
        return "Address{street='" + street + "', city='" + city + "', zip='" + zip + "'}";
    }

    private static String requireText(String value, String field) {
        Objects.requireNonNull(value, field + " must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value;
    }
}
