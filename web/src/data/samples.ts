export const SAMPLE_JSON = `{
  "id": 42,
  "full_name": "Ada Lovelace",
  "email": "ada@example.com",
  "active": true,
  "score": 98.5,
  "address": {
    "street": "12 Analytical Engine Way",
    "city": "London",
    "zip": "N1 9GU"
  },
  "hobbies": ["mathematics", "computing"],
  "projects": [
    {
      "name": "Notes on the Analytical Engine",
      "year": 1843,
      "public": true
    },
    {
      "name": "Bernoulli number program",
      "year": 1842,
      "public": false
    }
  ]
}`;

export const SAMPLE_JAVA = `package com.example;

import java.util.List;

public class Person {
    private final String firstName;
    private final String lastName;
    private final int age;
    private final boolean active;
    private final Address address;
    private final List<String> hobbies;

    public Person(
            String firstName,
            String lastName,
            int age,
            boolean active,
            Address address,
            List<String> hobbies) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.age = age;
        this.active = active;
        this.address = address;
        this.hobbies = List.copyOf(hobbies);
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public int getAge() {
        return age;
    }

    public boolean isActive() {
        return active;
    }

    public Address getAddress() {
        return address;
    }

    public List<String> getHobbies() {
        return hobbies;
    }
}

class Address {
    private final String street;
    private final String city;
    private final String zip;

    public Address(String street, String city, String zip) {
        this.street = street;
        this.city = city;
        this.zip = zip;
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
}`;
