package com.minijson.adapter;

import com.minijson.core.JsonObject;
import com.minijson.core.JsonValue;
import com.minijson.exception.JsonMappingException;
import com.minijson.mapper.JsonAdapter;
import com.minijson.mapper.JsonMappingSupport;
import com.minijson.model.Address;
import java.util.Objects;

/** Maps {@link Address} values to JSON objects and validates them on read. */
public final class AddressAdapter implements JsonAdapter<Address> {
    @Override
    public JsonValue toJson(Address value) throws JsonMappingException {
        Objects.requireNonNull(value, "Address must not be null");
        return new JsonObject()
                .put("street", value.getStreet())
                .put("city", value.getCity())
                .put("zip", value.getZip());
    }

    @Override
    public Address fromJson(JsonValue json) throws JsonMappingException {
        JsonObject object = JsonMappingSupport.requireObject(json, "address");
        String street = JsonMappingSupport.requireString(object, "street", "address");
        String city = JsonMappingSupport.requireString(object, "city", "address");
        String zip = JsonMappingSupport.requireString(object, "zip", "address");
        try {
            return new Address(street, city, zip);
        } catch (IllegalArgumentException e) {
            throw new JsonMappingException("address: invalid address: " + e.getMessage(), e);
        }
    }
}
