package com.minijson.model;

import java.util.List;
import java.util.Objects;

/** Immutable person model with a defensively copied hobbies list. */
public final class Person {
    private final String name;
    private final int age;
    private final String email;
    private final Address address;
    private final List<String> hobbies;

    public Person(String name, int age, String email, Address address, List<String> hobbies) {
        this.name = requireText(name, "name");
        if (age < 0) {
            throw new IllegalArgumentException("age must not be negative");
        }
        this.age = age;
        this.email = Objects.requireNonNull(email, "email must not be null");
        if (!email.contains("@")) {
            throw new IllegalArgumentException("email must contain '@'");
        }
        this.address = Objects.requireNonNull(address, "address must not be null");
        this.hobbies = List.copyOf(Objects.requireNonNull(hobbies, "hobbies must not be null"));
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getEmail() {
        return email;
    }

    public Address getAddress() {
        return address;
    }

    public List<String> getHobbies() {
        return hobbies;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof Person that)) return false;
        return age == that.age
                && name.equals(that.name)
                && email.equals(that.email)
                && address.equals(that.address)
                && hobbies.equals(that.hobbies);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, age, email, address, hobbies);
    }

    @Override
    public String toString() {
        return "Person{name='" + name + "', age=" + age + ", email='" + email
                + "', address=" + address + ", hobbies=" + hobbies + "}";
    }

    private static String requireText(String value, String field) {
        Objects.requireNonNull(value, field + " must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value;
    }
}
