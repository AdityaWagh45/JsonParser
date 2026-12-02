package com.minijson.test;

import com.minijson.adapter.AddressAdapter;
import com.minijson.adapter.PersonAdapter;
import com.minijson.core.JsonArray;
import com.minijson.core.JsonNull;
import com.minijson.core.JsonObject;
import com.minijson.core.JsonString;
import com.minijson.core.JsonValue;
import com.minijson.exception.JsonMappingException;
import com.minijson.mapper.JsonMapper;
import com.minijson.model.Address;
import com.minijson.model.Person;
import java.util.List;

public final class MapperTest {
    private MapperTest() {}

    public static void runAll() throws Exception {
        mapsPeopleAndArrays();
        reportsInvalidMappingInputs();
    }

    private static void mapsPeopleAndArrays() throws Exception {
        AddressAdapter addressAdapter = new AddressAdapter();
        JsonMapper mapper = new JsonMapper();
        mapper.register(Address.class, addressAdapter);
        mapper.register(Person.class, new PersonAdapter(addressAdapter));
        Person ada = new Person(
                "Ada Lovelace", 36, "ada@example.com",
                new Address("12 Analytical Engine Way", "London", "N1"),
                List.of("mathematics", "programming"));

        JsonValue json = mapper.toJson(ada);
        Assert.assertEquals(ada, mapper.fromJson(json, Person.class));
        Assert.assertEquals(ada.getAddress(),
                mapper.fromJson(mapper.toJson(ada.getAddress()), Address.class));
        Assert.assertEquals(List.of("mathematics", "programming"),
                ada.getHobbies());
        Assert.assertThrows(UnsupportedOperationException.class,
                () -> ada.getHobbies().add("new hobby"));

        Person grace = new Person(
                "Grace Hopper", 85, "grace@example.com",
                new Address("1 Navy Way", "Arlington", "22201"),
                List.of("compilers"));
        JsonArray people = mapper.toJsonArray(List.of(ada, grace), Person.class);
        Assert.assertEquals(List.of(ada, grace),
                mapper.fromJsonArray(people, Person.class));
        Assert.assertEquals(JsonNull.INSTANCE, mapper.toJson(null));
    }

    private static void reportsInvalidMappingInputs() throws Exception {
        AddressAdapter addressAdapter = new AddressAdapter();
        JsonMapper mapper = new JsonMapper();
        mapper.register(Address.class, addressAdapter);
        mapper.register(Person.class, new PersonAdapter(addressAdapter));

        Assert.assertTrue(Assert.assertThrows(JsonMappingException.class,
                () -> mapper.fromJson(JsonNull.INSTANCE, Person.class))
                .getMessage().contains("person: expected a JSON object"),
                "Non-object root should be rejected");

        JsonObject missingName = validPersonJson();
        missingName.remove("name");
        Assert.assertTrue(Assert.assertThrows(JsonMappingException.class,
                () -> mapper.fromJson(missingName, Person.class))
                .getMessage().contains("person.name: missing"),
                "Missing field should include its path");

        Assert.assertTrue(Assert.assertThrows(JsonMappingException.class,
                () -> mapper.fromJson(validPersonJson().put("age", "36"), Person.class))
                .getMessage().contains("person.age: expected an integer"),
                "Wrong field type should be rejected");
        JsonMappingException fractional = Assert.assertThrows(JsonMappingException.class,
                () -> mapper.fromJson(validPersonJson().put("age", 36.5), Person.class));
        Assert.assertTrue(fractional.getCause() instanceof ArithmeticException,
                "Fractional integer conversion should preserve cause");

        Assert.assertThrows(JsonMappingException.class,
                () -> mapper.fromJsonArray(new JsonObject(), Person.class));
        Assert.assertThrows(JsonMappingException.class,
                () -> new JsonMapper().toJson(new Object()));
        Assert.assertThrows(JsonMappingException.class,
                () -> new JsonMapper().fromJson(new JsonString("x"), Person.class));
    }

    private static JsonObject validPersonJson() {
        return new JsonObject()
                .put("name", "Ada")
                .put("age", 36)
                .put("email", "ada@example.com")
                .put("address", new JsonObject()
                        .put("street", "12 Analytical Engine Way")
                        .put("city", "London")
                        .put("zip", "N1"))
                .put("hobbies", new JsonArray().add("math"));
    }
}
