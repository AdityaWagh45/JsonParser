import { describe, expect, it } from "vitest";
import { SAMPLE_JAVA } from "../data/samples";
import { javaToJson } from "./javaToJson";
import { DEFAULT_JAVA_TO_JSON_OPTIONS } from "./types";

const options = {
  ...DEFAULT_JAVA_TO_JSON_OPTIONS,
  rootClass: "",
};

describe("javaToJson", () => {
  it("reads a POJO, methods, lists, and a second top-level class", () => {
    const result = javaToJson(SAMPLE_JAVA, options);

    expect(result.diagnostics.some((item) => item.level === "error")).toBe(
      false,
    );
    expect(JSON.parse(result.output)).toEqual({
      firstName: "string",
      lastName: "string",
      age: 0,
      active: false,
      address: {
        street: "string",
        city: "string",
        zip: "string",
      },
      hobbies: ["string"],
    });
    expect(result.classNames).toEqual(["Person", "Address"]);
  });

  it("supports records and @JsonProperty names", () => {
    const result = javaToJson(
      `public record User(
          @JsonProperty("user_name") String name,
          int age,
          List<String> tags
      ) {}`,
      options,
    );

    expect(JSON.parse(result.output)).toEqual({
      user_name: "string",
      age: 0,
      tags: ["string"],
    });
  });

  it("honors @JsonIgnore and skips static and transient fields", () => {
    const result = javaToJson(
      `public class User {
          private String name;
          @JsonIgnore private String secret;
          private static int count = 1;
          private transient String cache;
      }`,
      options,
    );

    expect(JSON.parse(result.output)).toEqual({ name: "string" });
  });

  it("can omit unresolved fields with includeNulls disabled", () => {
    const source = `public class User {
      private String name;
      private Address address;
    }`;

    const withNulls = javaToJson(source, {
      ...options,
      includeNulls: true,
    });
    const withoutNulls = javaToJson(source, {
      ...options,
      includeNulls: false,
    });

    expect(JSON.parse(withNulls.output)).toEqual({
      name: "string",
      address: null,
    });
    expect(JSON.parse(withoutNulls.output)).toEqual({ name: "string" });
    expect(withNulls.diagnostics.some((item) => item.level === "warning")).toBe(
      true,
    );
  });

  it("selects a root class by name", () => {
    const result = javaToJson(
      `class First { String first; } class Second { int second; }`,
      {
        ...options,
        rootClass: "Second",
      },
    );

    expect(JSON.parse(result.output)).toEqual({ second: 0 });
  });

  it("reads enums and nested classes", () => {
    const result = javaToJson(
      `public class Order {
          private Status status;
          private Customer customer;
          enum Status { NEW, SHIPPED }
          static class Customer { private String name; }
      }`,
      options,
    );

    expect(JSON.parse(result.output)).toEqual({
      status: "NEW",
      customer: { name: "string" },
    });
  });

  it("handles an interface root with no fields", () => {
    const result = javaToJson("public interface Nothing {}", options);

    expect(result.diagnostics.some((item) => item.level === "error")).toBe(
      false,
    );
    expect(result.output).toBe("{}\n");
  });

  it("returns a clear error for an unknown root class", () => {
    const result = javaToJson("class User { String name; }", {
      ...options,
      rootClass: "Missing",
    });

    expect(result.output).toBe("");
    expect(result.diagnostics[0]?.level).toBe("error");
    expect(result.diagnostics[0]?.message).toContain("Missing");
    expect(result.classNames).toEqual(["User"]);
  });
});
