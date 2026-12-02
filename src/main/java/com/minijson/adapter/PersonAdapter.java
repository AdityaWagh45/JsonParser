package com.minijson.adapter;

import com.minijson.core.JsonArray;
import com.minijson.core.JsonObject;
import com.minijson.core.JsonValue;
import com.minijson.exception.JsonMappingException;
import com.minijson.mapper.JsonAdapter;
import com.minijson.mapper.JsonMappingSupport;
import com.minijson.model.Address;
import com.minijson.model.Person;
import java.util.List;
import java.util.Objects;

/** Maps people and composes an injected adapter for their nested addresses. */
public final class PersonAdapter implements JsonAdapter<Person> {
    private final AddressAdapter addressAdapter;

    /** Creates an adapter using the required address adapter. */
    public PersonAdapter(AddressAdapter addressAdapter) {
        this.addressAdapter = Objects.requireNonNull(
                addressAdapter, "AddressAdapter must not be null");
    }

    @Override
    public JsonValue toJson(Person value) throws JsonMappingException {
        Objects.requireNonNull(value, "Person must not be null");
        JsonArray hobbies = new JsonArray();
        for (String hobby : value.getHobbies()) {
            hobbies.add(hobby);
        }
        return new JsonObject()
                .put("name", value.getName())
                .put("age", value.getAge())
                .put("email", value.getEmail())
                .put("address", addressAdapter.toJson(value.getAddress()))
                .put("hobbies", hobbies);
    }

    @Override
    public Person fromJson(JsonValue json) throws JsonMappingException {
        JsonObject object = JsonMappingSupport.requireObject(json, "person");
        String name = JsonMappingSupport.requireString(object, "name", "person");
        int age = JsonMappingSupport.requireInt(object, "age", "person");
        String email = JsonMappingSupport.requireString(object, "email", "person");

        if (name.isBlank()) {
            throw new JsonMappingException("person.name: must not be blank");
        }
        if (age < 0) {
            throw new JsonMappingException("person.age: must not be negative");
        }
        if (!email.contains("@")) {
            throw new JsonMappingException("person.email: must contain '@'");
        }
        if (!object.has("address")) {
            throw new JsonMappingException("person.address: missing");
        }

        Address address = addressAdapter.fromJson(object.get("address"));
        List<String> hobbies = JsonMappingSupport.requireStringArray(
                object, "hobbies", "person");
        try {
            return new Person(name, age, email, address, hobbies);
        } catch (IllegalArgumentException e) {
            throw new JsonMappingException("person: invalid data: " + e.getMessage(), e);
        }
    }
}
