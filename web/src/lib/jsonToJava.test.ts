import { describe, expect, it } from "vitest";
import { jsonToJava } from "./jsonToJava";
import { DEFAULT_JSON_TO_JAVA_OPTIONS } from "./types";

const options = {
  ...DEFAULT_JSON_TO_JAVA_OPTIONS,
  packageName: "com.example",
};

describe("jsonToJava", () => {
  it("generates a POJO with nested classes and imports", () => {
    const result = jsonToJava(
      JSON.stringify({
        name: "Ada",
        age: 36,
        address: { city: "London", zip: "N1" },
        tags: ["math", "computing"],
      }),
      options,
    );

    expect(result.diagnostics.some((item) => item.level === "error")).toBe(
      false,
    );
    expect(result.output).toContain("package com.example;");
    expect(result.output).toContain("import java.math.BigDecimal;");
    expect(result.output).toContain("import java.util.List;");
    expect(result.output).toContain("public class Root {");
    expect(result.output).toContain("private String name;");
    expect(result.output).toContain("private BigDecimal age;");
    expect(result.output).toContain("private Address address;");
    expect(result.output).toContain("private List<String> tags;");
    expect(result.output).toContain("public static class Address {");
    expect(result.output).toContain("public BigDecimal getAge()");
    expect(result.output).toContain("public void setAge(BigDecimal age)");
  });

  it("supports records and primitive booleans", () => {
    const result = jsonToJava('{"name":"Ada","active":true,"score":1.5}', {
      ...options,
      style: "record",
      packageName: "",
    });

    expect(result.output).toContain("public record Root(");
    expect(result.output).toContain("String name");
    expect(result.output).toContain("boolean active");
    expect(result.output).toContain("BigDecimal score");
    expect(result.output).not.toContain("public class Root");
  });

  it("sanitizes keys and merges objects from an array", () => {
    const result = jsonToJava(
      '{"first-name":"Ada","users":[{"id":1,"name":"A"},{"id":2,"active":true}]}',
      options,
    );

    expect(result.output).toContain("// JSON key: \"first-name\"");
    expect(result.output).toContain("private String firstName;");
    expect(result.output).toContain("private List<User> users;");
    expect(result.output).toContain("public static class User {");
    expect(result.output).toContain("private BigDecimal id;");
    expect(result.output).toContain("private boolean active;");
  });

  it("supports array output and public fields", () => {
    const result = jsonToJava('{"tags":["a","b"],"count":2}', {
      ...options,
      style: "public-fields",
      collectionType: "array",
      numberType: "double",
      packageName: "",
    });

    expect(result.output).toContain("public String[] tags;");
    expect(result.output).toContain("public double count;");
    expect(result.output).not.toContain("getTags()");
  });

  it("wraps a root array in a class", () => {
    const result = jsonToJava('[{"id":1},{"id":2}]', {
      ...options,
      className: "People",
      packageName: "",
    });

    expect(result.output).toContain("private List<PeopleItem> items;");
    expect(result.output).toContain("public static class PeopleItem {");
    expect(result.output).toContain("private BigDecimal id;");
  });

  it("returns a readable parse error with a location", () => {
    const result = jsonToJava('{"name": }', options);

    expect(result.output).toBe("");
    expect(result.diagnostics[0]?.level).toBe("error");
    expect(result.diagnostics[0]?.message.length).toBeGreaterThan(0);
  });

  it("rejects scalar roots", () => {
    const result = jsonToJava("42", options);

    expect(result.output).toBe("");
    expect(result.diagnostics[0]?.level).toBe("error");
    expect(result.diagnostics[0]?.message).toContain("object or an array");
  });
});
