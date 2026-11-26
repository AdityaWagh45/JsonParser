# Phase 1 — Core Scalar Values and a Compact Writer

**Goal:** build the bottom of the JSON object tree: the `JsonValue` abstraction,
the scalar subclasses (`JsonString`, `JsonNumber`, `JsonBoolean`, `JsonNull`),
and a small `JsonWriter` that turns them into compact JSON text.

At the end of this phase you will be able to write:

```java
JsonValue value = new JsonString("hello");
System.out.println(value.toJson());   // "hello"

JsonValue number = new JsonNumber(42);
System.out.println(number.toJson());  // 42

JsonValue flag = JsonBoolean.TRUE;
System.out.println(flag.toJson());    // true

JsonValue nothing = JsonNull.INSTANCE;
System.out.println(nothing.toJson()); // null
```

Do not build arrays, objects, or the parser yet. Those come in the next phases.

---

## 1. The design

```text
JsonValue  (abstract)
│  getType()
│  write(JsonWriter)
│  toJson()
│  equals(), hashCode()
│
└── JsonPrimitive  (abstract; stores the JsonType)
    ├── JsonString
    ├── JsonNumber
    ├── JsonBoolean
    └── JsonNull
```

`JsonContainer` and its subclasses (`JsonArray`, `JsonObject`) will be added in
Phase 2. The hierarchy is deliberately multilevel:

- `JsonString` → `JsonPrimitive` → `JsonValue`

That gives you single inheritance, multilevel inheritance, and hierarchical
inheritance in one small design.

### Why an abstract class instead of an interface?

Use an **abstract class** when related classes share state or a partial
implementation and form a family. `JsonValue` is the family. It can also declare
abstract methods that every JSON value must implement.

Use an **interface** for a capability or contract that unrelated classes might
implement. Later, `JsonAdapter<T>` will be an interface: a `PersonAdapter` is
not "a kind of adapter"; it *can adapt* a `Person`.

### Why `JsonPrimitive`?

It stores the `JsonType` once, so `JsonString`, `JsonNumber`, `JsonBoolean`,
and `JsonNull` do not repeat the same field and `getType()` method. It also
gives us a genuine multilevel hierarchy for the syllabus.

---

## 2. Files to create in this phase

Create these files under `src/main/java/com/minijson/`:

```text
core/JsonType.java
core/JsonValue.java
core/JsonPrimitive.java
core/JsonString.java
core/JsonNumber.java
core/JsonBoolean.java
core/JsonNull.java
writer/JsonWriter.java
```

You will also edit:

```text
app/Main.java
```

Do not create `JsonContainer`, `JsonArray`, or `JsonObject` yet.

---

## 3. Step-by-step

### Step 3.1 — `JsonType`

`JsonType` is an `enum`: a fixed set of named constants. It replaces a group of
integer constants such as `#define STRING 1`.

Required constants:

```text
OBJECT, ARRAY, STRING, NUMBER, BOOLEAN, NULL
```

Add a method:

```java
public boolean isPrimitive()
```

It should return `true` for `STRING`, `NUMBER`, `BOOLEAN`, and `NULL`, and
`false` for `OBJECT` and `ARRAY`.

**Concept:** enums are classes. They can have fields, constructors, and methods.
The constants are the only instances.

**Checkpoint:** in JShell or a temporary `main`, print
`JsonType.STRING.isPrimitive()` and `JsonType.ARRAY.isPrimitive()`.

---

### Step 3.2 — `JsonWriter` (compact scalar writer)

`JsonWriter` is the output side of the library. It receives values and writes
JSON text to a `java.io.Writer`. It does not own the underlying writer, so it
does **not** close it. The code that creates the file/stream is responsible for
closing it. This is an important streams rule.

Required constructor:

```java
public JsonWriter(Writer out)
```

Required public methods:

```java
public void value(String value) throws IOException
public void value(BigDecimal value) throws IOException
public void value(long value) throws IOException
public void value(double value) throws IOException
public void value(boolean value) throws IOException
public void nullValue() throws IOException
public void flush() throws IOException
```

These overloaded `value` methods are **compile-time polymorphism** (method
overloading). The compiler chooses the version based on the argument type.
`JsonString.write` will call the `String` version, `JsonNumber.write` the
`BigDecimal` version, and `JsonBoolean.write` the `boolean` version.

Implementation requirements:

- Store the `Writer` in a `private final` field.
- Reject a `null` writer in the constructor.
- `value(String)`:
  - reject `null` (use `Objects.requireNonNull`);
  - write an opening double quote;
  - write the escaped string;
  - write a closing double quote.
- `value(BigDecimal)`:
  - reject `null`;
  - write `value.toPlainString()`. This avoids scientific notation and is easy
    to read. It also preserves trailing zeros from the `BigDecimal`.
- `value(long)`: write `Long.toString(value)`.
- `value(double)`:
  - reject `NaN` and positive/negative infinity with
    `IllegalArgumentException`; JSON has no representation for them;
  - otherwise write a valid decimal form. `BigDecimal.valueOf(value)` followed
    by `toPlainString()` is a good choice.
- `value(boolean)`: write `"true"` or `"false"`.
- `nullValue()`: write `"null"`.
- `flush()`: call `out.flush()`.

Private helper:

```java
private void writeEscaped(String text) throws IOException
```

Escape at least:

| Character | Output |
|---|---|
| `"` | `\"` |
| `\` | `\\` |
| backspace | `\b` |
| form feed | `\f` |
| newline | `\n` |
| carriage return | `\r` |
| tab | `\t` |
| other control chars below `0x20` | `\u00XX` |

Do not escape ordinary Unicode characters. A slash `/` does not have to be
escaped in JSON. A good loop reads one `char` at a time and uses a `switch`.

**Hint for the `\u` escape:** write the four hex digits manually, or use
`String.format("\\u%04x", (int) ch)`. For a small project, either is acceptable;
manual hex is faster and teaches bit operations.

**Concept — checked exception:** `Writer.write` can throw `IOException`. Java
requires us to declare or handle it. `JsonWriter` declares `throws IOException`;
callers decide what to do.

**Concept — ownership:** `JsonWriter` does not implement `AutoCloseable`
because closing it would close a writer it does not own. `JsonIO` will own the
file streams in Phase 5.

**Checkpoint:** write a tiny temporary test:

```java
StringWriter buffer = new StringWriter();
JsonWriter writer = new JsonWriter(buffer);
writer.value("a\"b\n");
writer.flush();
System.out.println(buffer.toString());
```

Expected output (the backslash sequences are literal characters):

```text
"a\"b\n"
```

Remove or replace the temporary test after it works.

---

### Step 3.3 — `JsonValue`

`JsonValue` is the abstract base class.

Required constructor:

```java
protected JsonValue()
```

It is `protected` so only subclasses can call it. `JsonValue` is abstract, so
`new JsonValue()` is illegal anyway; the protected constructor documents the
intent.

Required abstract methods:

```java
public abstract JsonType getType();
public abstract void write(JsonWriter writer) throws IOException;
```

Required concrete methods:

```java
public final String toJson()
public final String toPrettyJson()   // add this in Phase 5
@Override
public final String toString()
```

For now, implement only `toJson()` and `toString()`. Add `toPrettyJson()` in
Phase 5 when `JsonWriter` supports indentation.

Also declare the value-equality contract:

```java
@Override
public abstract boolean equals(Object other);

@Override
public abstract int hashCode();
```

Why abstract? Every JSON value must decide what equality means. A JSON string
is equal to another string with the same contents; a JSON number has numeric
equality; an array will compare its elements. Forcing the subclasses to
implement these methods prevents accidental identity comparison.

#### `toJson()` logic

`toJson()` serializes the value into memory:

1. Create a `StringWriter`.
2. Create a `JsonWriter` around it.
3. Call `write(writer)` on `this`. This is **dynamic binding**: the JVM calls
   the override for the actual object type.
4. Flush the writer.
5. Return the buffer's string.

`StringWriter` does not really fail, but `write` declares `IOException`, so the
compiler still requires handling. Wrap an impossible `IOException` in
`UncheckedIOException` with a clear message. Do not silently swallow it.

Do not catch `Exception`; catch the specific `IOException`. This is part of
good exception practice.

#### `toString()` logic

Return `toJson()`. Make it `final` so subclasses cannot accidentally return a
different format and break debugging.

**Trap:** do not make `JsonWriter.value(String)` call `toString()` on a
`JsonValue`. It receives a plain `String`, not a `JsonValue`. There is no
recursion in this design.

**Concept — static vs dynamic binding:**

- `writer.value("text")` vs `writer.value(42L)` is resolved by the compiler:
  **static binding / overloading**.
- `value.write(writer)` where `value` is declared as `JsonValue` is resolved at
  runtime from the object's actual class: **dynamic binding / overriding**.

You will see both in the same method.

---

### Step 3.4 — `JsonPrimitive`

`JsonPrimitive` is an abstract class between `JsonValue` and the four scalar
classes.

Required field:

```java
private final JsonType type;
```

Required constructor:

```java
protected JsonPrimitive(JsonType type)
```

Validate that `type.isPrimitive()` is true. If someone tries to create a
primitive with `JsonType.OBJECT`, throw `IllegalArgumentException`. This is
defensive programming and keeps the hierarchy consistent.

Required method:

```java
@Override
public final JsonType getType()
```

Return the stored type. Make it `final` so a subclass cannot lie about its type.

**Concepts:**

- `super(...)` in a subclass constructor calls this constructor.
- `final` field: assigned once in the constructor.
- `final` method: cannot be overridden.
- `protected`: subclasses in other packages can call the constructor, but
  unrelated code cannot.

---

### Step 3.5 — `JsonString`

`JsonString` represents a JSON string.

Required field:

```java
private final String value;
```

Required constructor:

```java
public JsonString(String value)
```

- Call `super(JsonType.STRING)`.
- Reject `null` with `Objects.requireNonNull`. Java `null` is not JSON null;
  JSON null is `JsonNull.INSTANCE`.
- Store the value.

Required methods:

```java
public String getValue()
@Override public void write(JsonWriter writer) throws IOException
@Override public boolean equals(Object other)
@Override public int hashCode()
```

`write` should call `writer.value(value)`. That method handles quotes and
escaping.

`equals`:

- If `other == this`, return `true`.
- If `other` is not a `JsonString`, return `false`.
- Cast and compare the two `value` fields with `String.equals`, not `==`.

`hashCode`: return `value.hashCode()`.

Make the class `final`. A JSON string has no meaningful subclasses, and
immutability is easier to guarantee.

**Concept — encapsulation:** the field is private and there is no setter. Once
constructed, the object cannot change. This is an immutable value object.

---

### Step 3.6 — `JsonNumber`

`JsonNumber` represents a JSON number. Use `java.math.BigDecimal`, not
`double`, as the stored value. JSON numbers are decimal text; `BigDecimal`
preserves decimal precision and avoids binary floating-point surprises such as
`0.1 + 0.2`.

Required field:

```java
private final BigDecimal value;
```

Required constructors:

```java
public JsonNumber(BigDecimal value)
public JsonNumber(long value)
public JsonNumber(int value)
public JsonNumber(double value)
public JsonNumber(String value)
```

- `BigDecimal` constructor: `super(JsonType.NUMBER)`, reject `null`, store.
- `long` constructor: delegate to the `BigDecimal` constructor with
  `BigDecimal.valueOf(value)`. Use `this(...)`.
- `int` constructor: delegate to the `long` constructor. This demonstrates
  constructor overloading and `this(...)`.
- `double` constructor: reject `NaN` and infinities, then use
  `BigDecimal.valueOf(value)`. Do **not** use `new BigDecimal(double)`; it
  exposes the binary approximation.
- `String` constructor: reject `null`, use `new BigDecimal(value)`. This
  constructor is for programmer convenience and later for the parser. The
  parser will separately enforce JSON number syntax (no leading zeros, etc.).

Required methods:

```java
public BigDecimal getValue()
public int intValueExact()
public long longValueExact()
public double doubleValue()
public boolean isIntegral()
@Override public void write(JsonWriter writer) throws IOException
@Override public int compareTo(JsonNumber other)
@Override public boolean equals(Object other)
@Override public int hashCode()
```

Make `JsonNumber` implement `Comparable<JsonNumber>`. This replaces C++'s
comparison operator overloading with a named method.

`write` calls `writer.value(value)`.

`isIntegral`: a number is integral if its value has no fractional part. Hint:
`value.stripTrailingZeros().scale() <= 0`. Test with `1`, `1.0`, `1.5`, and
`1000`.

`intValueExact` and `longValueExact` should delegate to `BigDecimal`'s exact
conversion methods. They throw `ArithmeticException` if the number does not fit
or has a fractional part. That is acceptable for now; the mapper will translate
it into a `JsonMappingException` later.

**Equality decision:** JSON `1` and `1.0` represent the same numeric value.
Use `BigDecimal.compareTo(...) == 0` for equality, not `BigDecimal.equals(...)`,
because `equals` also compares scale. For `hashCode`, normalize first:
`value.stripTrailingZeros().hashCode()`. Be careful with zero; if
`stripTrailingZeros()` produces an unexpected scale for zero, special-case
`signum() == 0` and return `0`. The important contract is: if two numbers are
equal by `compareTo`, they must have the same hash code.

**Checkpoint:**

```java
new JsonNumber(1).equals(new JsonNumber(1.0))  // true
new JsonNumber(1).hashCode() == new JsonNumber(1.0).hashCode() // true
new JsonNumber(1).compareTo(new JsonNumber(2)) // negative
```

---

### Step 3.7 — `JsonBoolean`

`JsonBoolean` represents `true` and `false`.

Because there are only two values, create two shared constants:

```java
public static final JsonBoolean TRUE = new JsonBoolean(true);
public static final JsonBoolean FALSE = new JsonBoolean(false);
```

Use a private constructor so no other instances can be created. Add:

```java
public static JsonBoolean of(boolean value)
```

It returns `TRUE` or `FALSE`. This is a **factory method** and a simple
**flyweight** pattern: the two objects are reused.

Required methods:

```java
public boolean getValue()
@Override public void write(JsonWriter writer) throws IOException
@Override public boolean equals(Object other)
@Override public int hashCode()
```

`write` calls `writer.value(value)`.

**Concept — static members:** `TRUE` and `FALSE` belong to the class, not to an
individual object. You call `JsonBoolean.TRUE`, not
`new JsonBoolean(true)`.

**Concept — private constructor:** it prevents outside code from creating a
third boolean object. Combined with a static factory, it controls object
creation.

---

### Step 3.8 — `JsonNull`

`JsonNull` represents the JSON `null` literal. Use exactly one instance:

```java
public static final JsonNull INSTANCE = new JsonNull();
```

Private constructor, no fields. `getType()` comes from `JsonPrimitive` with
`JsonType.NULL`.

Required methods:

```java
@Override public void write(JsonWriter writer) throws IOException
@Override public boolean equals(Object other)
@Override public int hashCode()
```

`write` calls `writer.nullValue()`.

`equals` returns true for any `JsonNull` (there is only one, but this keeps the
contract clear). `hashCode` can return `0`.

**Important distinction:** `JsonNull.INSTANCE` is a real object representing
JSON `null`. Java `null` means "no object/reference". Later, `JsonObject.get`
will return Java `null` when a key is absent, but `JsonNull.INSTANCE` when the
key exists with a JSON null value. Do not confuse them.

---

### Step 3.9 — Update `Main` with a scalar demo

Add a private static method to `Main`, for example:

```java
private static void runScalarDemo()
```

Inside it, create one value of each scalar type, store them in a
`JsonValue[]` or `List<JsonValue>`, and print each one with `toJson()`.

Use a base-class reference to demonstrate polymorphism:

```java
JsonValue[] values = {
    new JsonString("hello"),
    new JsonNumber(42),
    JsonBoolean.TRUE,
    JsonNull.INSTANCE
};

for (JsonValue value : values) {
    System.out.println(value.toJson());
}
```

Write the loop yourself. Then call `runScalarDemo()` from `main` when there are
no command-line arguments, or add a `scalars` command. Keep the `main` method
simple; we will replace the demo with a real CLI later.

**Concept — message passing:** `value.toJson()` sends a message to the object;
the object uses its own `write` implementation. The loop does not need to know
which concrete class it is holding.

---

## 4. Checkpoint tests

Run these manually in `Main` or JShell. Do not move on until they pass.

| Expression | Expected result |
|---|---|
| `new JsonString("hello").toJson()` | `"hello"` including the quotes |
| `new JsonString("a\"b").toJson()` | `"a\"b"` with the quote escaped |
| `new JsonString("line\nbreak").toJson()` | `"line\nbreak"` with a literal backslash-n |
| `new JsonString("back\\slash").toJson()` | `"back\\slash"` with a double backslash |
| `new JsonNumber(42).toJson()` | `42` |
| `new JsonNumber(-7).toJson()` | `-7` |
| `new JsonNumber(3.14).toJson()` | `3.14` |
| `new JsonNumber("1.2300").toJson()` | `1.2300` (scale preserved) |
| `new JsonNumber(1).equals(new JsonNumber(1.0))` | `true` |
| `new JsonNumber(1).hashCode() == new JsonNumber(1.0).hashCode()` | `true` |
| `JsonBoolean.TRUE.toJson()` | `true` |
| `JsonBoolean.FALSE.toJson()` | `false` |
| `JsonNull.INSTANCE.toJson()` | `null` |
| `new JsonString("x").toString()` | `"x"` |
| `((JsonValue) new JsonNumber(5)).toJson()` | `5` |
| `new JsonString(null)` | exception (null is not JSON null) |
| `new JsonNumber(Double.NaN)` | `IllegalArgumentException` |

Also check:

- [ ] `JsonType.STRING.isPrimitive()` is `true`.
- [ ] `JsonType.ARRAY.isPrimitive()` is `false`.
- [ ] `JsonString` and `JsonNumber` are `final`.
- [ ] `JsonValue` cannot be instantiated directly.
- [ ] `JsonPrimitive` cannot be instantiated directly.
- [ ] Every override has `@Override`.
- [ ] `JsonWriter` does not close the `Writer` it receives.
- [ ] `toJson()` catches only `IOException`, not `Exception`.

---

## 5. Concepts to be able to explain

Before moving on, write one or two sentences for each:

1. **Encapsulation:** why are the fields private?
2. **Data abstraction:** what does `JsonValue` expose, and what does it hide?
3. **Inheritance:** what does `JsonString extends JsonPrimitive` mean?
4. **Multilevel inheritance:** name the three levels from `JsonString` to
   `JsonValue`.
5. **Polymorphism:** why can a `JsonValue` variable hold a `JsonString`?
6. **Dynamic binding:** which `write` method runs when the variable is declared
   as `JsonValue` but the object is a `JsonNumber`?
7. **Static binding:** why does `writer.value(42)` choose the `long` overload?
8. **Constructor overloading:** why does `JsonNumber` have five constructors?
9. **`this(...)`:** where is it used, and what does it do?
10. **`super(...)`:** where is it used, and what does it do?
11. **`final` class vs `final` field vs `final` method:** give one example of
    each from this phase.
12. **`static`:** why are `JsonNull.INSTANCE` and `JsonBoolean.TRUE` static?
13. **Singleton/flyweight:** how does the private constructor help?
14. **`equals`/`hashCode` contract:** why must equal numbers have equal hash
    codes?
15. **Checked exception:** why does `JsonWriter.value` declare
    `throws IOException`?
16. **`toString`:** why is it `final` in `JsonValue`?
17. **Java `null` vs JSON null:** what is the difference?
18. **`BigDecimal` vs `double`:** why use `BigDecimal` for JSON numbers?

---

## 6. Common mistakes

- Using `==` to compare `String` values. Use `.equals`.
- Forgetting `super(JsonType.STRING)` in `JsonString`; the compiler will complain
  because `JsonPrimitive` has no no-argument constructor.
- Making `JsonValue.getType()` abstract in `JsonValue` and also in
  `JsonPrimitive` without a concrete implementation. `JsonPrimitive` should
  implement it once, `final`.
- Making `JsonValue.toString()` call `toJson()` and `toJson()` call
  `toString()` — infinite recursion.
- Catching `Exception` in `toJson()` instead of `IOException`.
- Letting `JsonWriter` close the caller's `Writer`. It must not.
- Forgetting to escape control characters, producing invalid JSON.
- Using `BigDecimal.equals` for numeric equality. It treats `1` and `1.0` as
  different because the scale differs.
- Forgetting to normalize `BigDecimal` in `hashCode`, breaking the
  `equals`/`hashCode` contract.
- Treating Java `null` as a JSON null. Use `JsonNull.INSTANCE`.
- Adding setters to immutable scalar classes.
- Writing `public JsonString()` as a no-argument constructor "just in case";
  it would allow an invalid empty value and weakens the design.

---

## 7. Journal prompts

1. Which class was hardest to design, and why?
2. What did `super(...)` and `this(...)` actually do in your constructors?
3. Where did you see dynamic binding happen?
4. What bug did the compiler catch for you?
5. What bug did the compiler *not* catch, and how did you find it?
6. Why is `JsonWriter` separate from `JsonValue` instead of putting all
   serialization inside the value classes?

---

## 8. When you are done

Send me:

- the list of files you created;
- one compile error you hit and how you fixed it;
- the output of your scalar demo;
- your answer to concept question 14 (the `equals`/`hashCode` contract).

Then we will review the code and start Phase 2: `JsonContainer`, `JsonArray`,
`JsonObject`, and nested values.
