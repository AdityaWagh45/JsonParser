# Syllabus Map — C++ Topics to Java and MiniJSON

Your syllabus is written for C++, but you are building the project in Java.
This document maps every listed topic to:

1. the Java idea that replaces it, or an explanation when Java has no direct
   equivalent;
2. the part of MiniJSON where you will practice it;
3. the phase where it appears.

MiniJSON cannot literally implement C++ pointers, destructors, operator
overloading, or multiple class inheritance because Java does not have them.
For those topics you will learn the C++ concept, the Java alternative, and why
the languages differ. That is part of the OOP learning, not a gap in the
project.

---

## Unit 1 — Fundamentals of Object-Oriented Programming

| Syllabus topic | Java equivalent / explanation | Where in MiniJSON | Phase |
|---|---|---|---|
| Need for OOP | Group data and behavior, hide details, reuse through inheritance, and swap implementations through polymorphism. | The whole library: a JSON tree, parser, writer, mapper, and config service. | all |
| Objects | A runtime instance of a class, allocated with `new`; a reference points to it. | `JsonString`, `JsonNumber`, `JsonObject`, `JsonParser` instances. | 1–4 |
| Classes | A blueprint containing fields, constructors, and methods. | Every `.java` file with a class. | 1+ |
| Data members | Fields, usually `private` and `final` when possible. | `JsonString.value`, `JsonNumber.value`, `JsonObject.members`. | 1–2 |
| Methods | Functions that belong to a class; instance or `static`. | `write`, `getValue`, `parse`, `toJson`, `size`. | 1+ |
| Namespaces | Java packages group related classes and control access. | `com.minijson.core`, `.parser`, `.writer`, `.mapper`, `.config`, `.app`. | 0+ |
| Data encapsulation | Private fields plus public methods that validate access. | `Person` with private fields and getters/setters; `JsonObject` with `put/get`. | 1–7 |
| Data abstraction | Expose a simple contract and hide the representation. | `JsonValue` exposes `getType()` and `write()`; `JsonAdapter<T>` hides mapping details. | 1, 6 |
| Information hiding | Keep implementation details private or package-private. | `JsonTokenizer` state; `JsonWriter` stack; `Token` is package-private. | 1–4 |
| Inheritance | A class reuses and specializes another class with `extends`. | `JsonString extends JsonPrimitive extends JsonValue`. | 1–2 |
| Polymorphism | One reference type can refer to different concrete objects. | `JsonValue value = new JsonString("x"); value.write(writer);` | 1–2 |
| Static binding | The compiler chooses the method from the reference/argument types. | Overloaded `JsonWriter.value(...)` and `JsonIO.read(...)` methods. | 1, 5 |
| Dynamic binding | The JVM chooses the overridden method from the actual object type. | `JsonValue.write()` dispatches to `JsonString.write()`, `JsonObject.write()`, etc. | 1–2 |
| Message passing | One object calls another object's method. | `JsonParser` calls `JsonTokenizer`; `JsonObject.write` calls each child's `write`. | 1–4 |
| Benefits of OOP | Reuse, modularity, maintainability, testability, extensibility. | Adding a new adapter does not change the parser; adding a new value type does not change the parser's control flow. | all |
| C++ as an OOP language | Java is also class-based and object-oriented, with different rules. | See the Java vs C++ table below. | all |
| C++ programming basics | Java has similar control structures but different syntax and types. | `if`, `switch`, `for`, `while`, arrays, strings, enums. | 0–4 |
| Data types | Java primitives (`int`, `long`, `double`, `boolean`, `char`), wrappers (`Integer`, `Long`, `Double`, `Boolean`), `String`, and `BigDecimal`. | `JsonNumber` uses `BigDecimal`; `JsonBoolean` uses `boolean`. | 1 |
| Structure | Java has no `struct`; use a class (or a `record` in modern Java). | `Address`, `Person`, `AppConfig`. | 6–7 |
| Enumeration | `enum` is a full class with constants and methods. | `JsonType`, `TokenType`. | 1, 3 |
| Control structures | `if/else`, `switch`, `for`, `while`, `do/while`, enhanced `for`. | Parser loops, tokenizer `switch`, CLI `switch`. | 0–7 |
| Arrays | Fixed-size arrays and the `String[] args` parameter. Prefer `List` for growable collections. | `String[] args` in `Main`; `JsonValue[]` in examples; `List<JsonValue>` in `JsonArray`. | 0–2 |
| Strings | `String` is immutable; `StringBuilder` is mutable and efficient for building text. | `JsonString` stores a `String`; tokenizer builds decoded strings with `StringBuilder`. | 1, 3 |
| Access specifiers | `public`, `private`, `protected`, and package-private (no keyword). | Public API classes/methods; private fields; protected constructors; package-private tokenizer internals. | 0+ |

---

## Unit 2 — Functions and Pointers

| Syllabus topic | Java equivalent / explanation | Where in MiniJSON | Phase |
|---|---|---|---|
| Introducing functions | Methods; static methods belong to the class, instance methods to an object. | `JsonIO.read`, `JsonString.getValue`, `JsonParser.parse`. | 1+ |
| Constructor | A special method with the class name and no return type; initializes the object. | `new JsonString("x")`, `new JsonNumber(42)`, `new JsonParser()`. | 1+ |
| Destructor | Java has no destructors. The garbage collector reclaims unreachable objects. For files/streams, use `AutoCloseable` and try-with-resources. | `JsonIO` closes `Reader`/`Writer`; `JsonWriter` flushes but does not own the stream. | 5 |
| Objects and memory requirements | Objects live on the heap; variables hold references; the GC frees unreachable objects. No manual `delete`. | Every `new Json...` object; `StringBuilder` in the tokenizer. | 1+ |
| Static member variables | `static` fields belong to the class, not an instance. | `JsonNull.INSTANCE`, `JsonBoolean.TRUE`, `JsonBoolean.FALSE`, `JsonParser.MAX_DEPTH`. | 1, 4 |
| Static member functions | `static` methods have no `this` and are called through the class. | `JsonIO.read(...)`, `JsonIO.write(...)`, `JsonBoolean.of(...)`. | 1, 5 |
| Inline function | No `inline` keyword. The JIT compiler may inline hot methods; `final`/`private` can help but are not required. | Small methods such as `getValue`, `size`, `isEmpty`. | 1–2 |
| Friend function | Java has no `friend`. Use package-private access, a public method, a nested class, or composition. | `JsonTokenizer` and `Token` are package-private so the parser can use them without exposing them to the world. | 3 |
| Characteristics of constructors | Same name as class; no return type; can be overloaded; can be private; can throw; can call another constructor with `this(...)` or a superclass constructor with `super(...)`. | `JsonNumber` overloads; `JsonNull` private constructor; `JsonBoolean` private constructor. | 1 |
| Types of constructors | Default, parameterized, copy, and private/singleton constructors. Java has no implicit copy constructor; write a copy constructor or copy factory if needed. | `JsonArray()` default; `JsonNumber(BigDecimal)` parameterized; `JsonNull()` private; optional `JsonArray(JsonArray other)` copy constructor. | 1–2 |
| Constructor overloading | Same name, different parameter lists. Return type alone cannot distinguish overloads. | `JsonNumber(int)`, `JsonNumber(long)`, `JsonNumber(double)`, `JsonNumber(BigDecimal)`, `JsonNumber(String)`. | 1 |
| Dynamic initialization of an object | Initialize fields from constructor parameters, other objects, or static initialization blocks. | `JsonObject(Map)` copies entries; `Person` validates and stores fields; `JsonMapper` registers adapters. | 1–7 |
| Constructor with default arguments | Java has no default parameter values. Use overloaded constructors, a builder, or a small options object. | `JsonWriter(Writer)` delegates to `JsonWriter(Writer, false, 2)` later. | 1, 5 |
| Pointers: declaring and initializing | Java has references, not pointers. A reference can be `null` or point to an object; there is no pointer arithmetic. | `JsonValue value = new JsonString("x");` | 1+ |
| Indirection operators (`*`, `->`, `&`) | No `*`, `->`, or address-of. Use `.` to call methods and access fields. | `value.getType()`, `writer.value(...)`. | 1+ |
| Memory management: `new` and `delete` | `new` allocates; the GC reclaims memory. `delete` does not exist. Use try-with-resources for non-memory resources. | `new JsonObject()`, `try (Reader r = ...)`. | 1, 5 |
| Pointers to objects | Object references. | `JsonValue` references to subclass objects. | 1+ |
| `this` pointer | `this` refers to the current object. Use it to disambiguate fields, call another constructor, or return the object for chaining. | `this.value = value;`, `this(...)`, `return this;` in `JsonArray.add`. | 1–2 |
| Arrays of pointers | Arrays of references, or preferably `List<JsonValue>`. | `JsonArray` stores `List<JsonValue>`. | 2 |
| Function pointers | Functional interfaces, lambdas, and method references. | `JsonAdapter<T>` is a functional-style interface; later you can pass lambdas. | 6 |
| Pointers to pointers | No direct equivalent. Use a wrapper object, a one-element array, or a collection if you need indirection. | Not needed in MiniJSON; explained conceptually. | — |
| Pointer to derived classes | Upcasting: a base reference can point to a derived object. | `JsonValue v = new JsonNumber(3.14);` | 1 |
| Passing pointers to functions | Java passes references by value: the method can mutate the object, but reassigning the parameter does not change the caller's variable. | `JsonMapper.toJson(value)`, `JsonWriter` receives a `Writer` reference. | 1+ |

---

## Unit 3 — Inheritance and Polymorphism

| Syllabus topic | Java equivalent / explanation | Where in MiniJSON | Phase |
|---|---|---|---|
| Base class and derived class | `extends`; the base is the superclass, the derived is the subclass. | `JsonValue` → `JsonPrimitive` → `JsonString`. | 1 |
| Protected members | `protected` is visible to subclasses and to classes in the same package. Use it for constructors or carefully chosen extension points. | `protected JsonValue()`, `protected JsonPrimitive(JsonType)`, `protected JsonContainer()`. | 1–2 |
| Overriding member functions | A subclass provides a new implementation with the same signature; use `@Override`. | `write`, `equals`, `hashCode`, `size`. | 1–2 |
| Class hierarchies | Trees of related classes. | `JsonValue` hierarchy; `Person`/`Address` model. | 1–2 |
| Public and private inheritance | Java only has public inheritance (`extends`). Use composition for "implemented in terms of" relationships. | `JsonArray` *has a* `List`, not `extends ArrayList`; this is composition. | 2 |
| Single inheritance | One direct superclass. | `JsonString extends JsonPrimitive`. | 1 |
| Multilevel inheritance | A chain of superclasses. | `JsonString` → `JsonPrimitive` → `JsonValue`. | 1 |
| Hierarchical inheritance | One base class with several subclasses. | `JsonValue` has `JsonPrimitive` and `JsonContainer`; `JsonPrimitive` has four subclasses. | 1–2 |
| Multiple inheritance | Java does not allow multiple class inheritance. A class can implement several interfaces. | `JsonArray implements Iterable<JsonValue>`; later `JsonObject implements Iterable<Map.Entry<...>>`. | 2 |
| Hybrid inheritance | A class plus one or more interfaces. | A class extends one base and implements interfaces. | 2 |
| Ambiguity in multiple inheritance | C++ diamond problem. Java interfaces can create default-method conflicts; the class must override and can call `Interface.super.method()`. | Optional `labs/DiamondLab.java`. | lab |
| Virtual base class | No virtual inheritance. Use interfaces or composition to share a contract/behavior. | `Iterable`, `JsonAdapter`, composition in `JsonMapper`. | 2, 6 |
| Abstract class | Declared `abstract`; cannot be instantiated; may contain abstract and concrete methods. | `JsonValue`, `JsonPrimitive`, `JsonContainer`. | 1–2 |
| Friend class | No `friend`. Package-private access or a nested class can provide limited collaboration. | `JsonTokenizer` and `Token` are package-private. | 3 |
| Introduction to polymorphism | Many forms: overloading (compile time) and overriding (runtime). | Both appear in the library. | 1–2 |
| Types of polymorphism | Compile-time (overloading) and runtime (overriding); Java also has generic polymorphism. | `JsonWriter.value` overloads; `JsonValue.write` overrides; `JsonAdapter<T>`. | 1–6 |
| Operator overloading | Java does not support it. Use named methods such as `equals`, `hashCode`, `toString`, `compareTo`, `add`, and `put`. | `JsonNumber.compareTo`; `JsonArray.add`; `JsonObject.put`; `equals`/`hashCode`. | 1–2 |
| Overloading unary operators | No operator overloading. Write a method such as `negate()` if needed. | Optional `JsonNumber.negate()`. | 1 |
| Overloading binary operators | No operator overloading. Write methods such as `add`, `plus`, or `compareTo`. | `JsonNumber.add(JsonNumber)`, `compareTo`. | 1 |
| Function overloading | Same method name, different parameter lists. | `JsonNumber` constructors; `JsonWriter.value`; `JsonIO.read/write`. | 1, 5 |
| Runtime polymorphism — pointer to base class | Base-class reference to a derived object; the JVM dispatches to the actual type. | `JsonValue` array/list; `for (JsonValue v : values) v.write(writer);` | 1–2 |
| Virtual function and its significance | Java instance methods are virtual by default. `final` prevents overriding; `static` and `private` methods are not polymorphic. | `write` is abstract; concrete overrides are selected at runtime. | 1–2 |
| Pure virtual function | `abstract` method; the class must be abstract unless all abstract methods are implemented. | `JsonValue.write`, `JsonValue.getType`, `JsonPrimitive`/`JsonContainer` contracts. | 1–2 |
| Virtual destructor | No destructors. The GC handles memory; use `AutoCloseable`/try-with-resources for deterministic cleanup. | `JsonIO` with `Reader`/`Writer`; no `delete`. | 5 |
| `super` keyword | Calls a superclass constructor or method. | Constructor chaining with `super(JsonType.STRING)`; `super.method()` demonstrated in a lab. | 1, lab |

---

## Unit 4 — Exception Handling and Templates

| Syllabus topic | Java equivalent / explanation | Where in MiniJSON | Phase |
|---|---|---|---|
| Exception handling fundamentals | `Throwable` → `Exception`/`Error`; checked vs unchecked; stack unwinding; `try`/`catch`/`finally`. | Parser and file I/O errors. | 3–5 |
| Other error handling techniques | Return codes, boolean flags, `null`, `Optional`, validation, and exceptions. Explain when each is appropriate. | `JsonObject.get` returns `null` when absent; parser throws on invalid syntax. | 1–4 |
| Simple exception handling — divide by zero | `10 / 0` throws `ArithmeticException` (unchecked). | Optional `labs/ExceptionLab.java`. | lab |
| Multiple catching | Multiple `catch` blocks, or multi-catch with `|`; catch specific types before general ones. | `catch (JsonParseException | JsonFileException e)` in `Main`. | 7 |
| Rethrowing an exception | `throw e;` or wrap: `throw new JsonFileException("...", e);`; preserve the cause. | `JsonIO` wraps `IOException`; CLI rethrows or reports. | 5, 7 |
| Exception specifications | Java uses a `throws` clause for checked exceptions; there is no C++-style dynamic exception specification. | `parse(Reader) throws IOException, JsonParseException`. | 3–5 |
| User-defined exceptions | Extend `Exception` (checked) or `RuntimeException` (unchecked). | `JsonException` hierarchy. | 3 |
| Processing unexpected exceptions | `finally`, try-with-resources, a top-level catch in `main`, and optionally a default uncaught exception handler. | `Main` catches unexpected runtime exceptions and prints a safe message. | 7 |
| Constructor, destructor, and exception handling | If a constructor throws, the object is not created. There is no destructor; try-with-resources closes resources. Suppressed exceptions may appear. | `Person` constructor validation; `JsonIO` try-with-resources. | 5–7 |
| Exception and inheritance | A catch block for a base exception catches subclass exceptions. | `catch (JsonException e)` catches parse, mapping, and file exceptions. | 3–7 |
| Templates — the power of templates | Java generics provide compile-time type safety and reuse, with type erasure at runtime. | `JsonAdapter<T>`, `JsonMapper` generic methods. | 6 |
| Function template | Generic method with a type parameter. | `<T> JsonValue toJson(T value)`, `<T> T fromJson(JsonValue, Class<T>)`. | 6 |
| Overloading function templates | Generic overloads can clash after erasure; use different parameter counts/types or bounded types. | `JsonMapper.toJson(T)` vs `toJsonArray(Iterable<? extends T>, Class<T>)`. | 6 |
| Class template | Generic class/interface with type parameters. | `JsonAdapter<T>`; optionally `Box<T>` in a lab. | 6 |
| Non-type template parameters | Java generics only accept type parameters. Use constructor arguments, enums, or `Class<T>` tokens instead. | `JsonMapper` uses `Class<T>` because `T` is erased. | 6 |
| Template and friend generic functions | No `friend`; use static generic methods or package-private helpers. | Generic static helpers in `JsonMapper` or `JsonIO`. | 6 |
| `typename` and `export` keywords | Not applicable in Java. Generic type syntax is `<T>`; there is no `export` template keyword. | Generic declarations throughout the mapper. | 6 |
| Bounded type parameters | `<T extends SomeType>` restricts the type. | `<T extends JsonSerializable>` or adapter bounds. | 6 |
| Wildcards and type erasure | `? extends T`, `? super T`; runtime type information is erased, so pass `Class<T>` when you need it. | `Collection<? extends JsonValue>`; `JsonMapper.fromJson(json, Person.class)`. | 6 |

---

## Unit 5 — Files and Streams

| Syllabus topic | Java equivalent / explanation | Where in MiniJSON | Phase |
|---|---|---|---|
| Data hierarchy | Byte streams (`InputStream`/`OutputStream`) vs character streams (`Reader`/`Writer`). JSON is text, so use readers/writers. | `JsonParser.parse(Reader)`, `JsonWriter(Writer)`. | 4–5 |
| Streams and files | `Path`, `Files`, `FileReader`/`FileWriter`, `BufferedReader`/`BufferedWriter`. | `JsonIO.read(Path)`, `JsonIO.write(Path, ...)`. | 5 |
| Stream classes | `Reader`, `Writer`, `BufferedReader`, `BufferedWriter`, `StringReader`, `StringWriter`, `PrintWriter`. | Parser input; in-memory `toJson`; report output. | 5 |
| Stream errors | `IOException` and its subclasses; `UncheckedIOException`; try-with-resources. | `JsonIO` wraps `IOException` in `JsonFileException`. | 5 |
| Disk file I/O with streams | Read/write UTF-8 JSON files. | `data/config.json`; `ConfigService`. | 5–7 |
| File pointers | `mark`/`reset` when supported; `RandomAccessFile` for random access. The JSON parser reads sequentially and does not need file pointers. | Mentioned and demonstrated in a small lab if desired. | 5 |
| Error handling in file I/O | Catch, wrap, preserve the cause, and close resources. | `JsonIO`; `Main` prints a friendly error. | 5–7 |
| File I/O with member functions | Instance methods on a service vs static utility methods. | `ConfigService.load/save`; `JsonIO` static helpers. | 5–7 |
| Overloading extraction and insertion operators | Java cannot overload `<<`/`>>`. Use overloaded `read`/`parse`/`write` methods. | `JsonIO.read(String/Reader/Path)`, `JsonIO.write(...)`, `JsonParser.parse(...)`. | 4–5 |
| Memory as a stream object | `StringReader`, `StringWriter`, `ByteArrayInputStream`, `ByteArrayOutputStream`. | `JsonValue.toJson` writes to a `StringWriter`; parser tests use `StringReader`. | 4–5 |
| Command-line arguments | `public static void main(String[] args)`. | `Main` command dispatch. | 7 |
| Printer output file processing | `PrintWriter` writes formatted text to a file. | Optional `ReportWriter` using `PrintWriter`. | 7 |
| Primitive data processing | Parse/format numbers and booleans. | `JsonNumber`, `JsonBoolean`, tokenizer number grammar. | 1, 3 |
| Object data processing | Map Java objects to/from JSON. | `Person`, `Address`, `AppConfig`, adapters. | 6–7 |

---

## Unit 6 — Object-Oriented Programming with Java

| Syllabus topic | Java equivalent / explanation | Where in MiniJSON | Phase |
|---|---|---|---|
| Introduction to Java and its OOP features | Classes, objects, encapsulation, inheritance, interfaces, polymorphism, exceptions, generics, packages. | The whole project. | all |
| Java vs C++ | See the comparison table below. | Design decisions throughout. | all |
| Class and object in Java | `class` defines fields/constructors/methods; `new` creates an object. | `JsonString`, `JsonObject`, `JsonParser`. | 1+ |
| Access modifiers: public | Visible everywhere. | Public API classes and methods. | 1+ |
| Access modifiers: private | Visible only inside the declaring class. | Fields and helper methods. | 1+ |
| Access modifiers: protected | Visible in subclasses and the same package. | Protected constructors in abstract classes. | 1–2 |
| Access modifiers: default (package-private) | Visible only within the same package. | `JsonTokenizer`, `Token`, parser internals. | 3–4 |
| Single inheritance using `extends` | One direct superclass. | `JsonString extends JsonPrimitive`. | 1 |
| Multilevel inheritance using `extends` | A chain of superclasses. | `JsonString` → `JsonPrimitive` → `JsonValue`. | 1 |
| Method overriding using `super` | Call the superclass version with `super.method(...)`; call a superclass constructor with `super(...)`. | Constructor chaining in the value hierarchy; a small lab for `super.method()`. | 1, lab |
| Exception handling: `try`, `catch`, `throw`, `finally` | Java syntax and semantics; checked vs unchecked; try-with-resources. | Parser, `JsonIO`, `ConfigService`, `Main`. | 3–7 |

---

## C++ vs Java — key differences

| Topic | C++ | Java |
|---|---|---|
| Memory | Manual `new`/`delete`; destructors; RAII. | Garbage collection; no `delete`; try-with-resources for non-memory resources. |
| Pointers | Pointers, references, pointer arithmetic, `->`, `&`, `*`. | Object references only; no pointer arithmetic; `.` for members. |
| Multiple inheritance | Multiple base classes; virtual inheritance; diamond ambiguity. | One superclass; multiple interfaces; default-method conflicts. |
| Operator overloading | Supported for user-defined types. | Not supported; use named methods. |
| Templates | Templates, specialization, non-type parameters, `typename`, `export`. | Generics, type erasure, bounded types, wildcards; no non-type parameters. |
| Destructors | Deterministic destruction; virtual destructors for polymorphic deletion. | No destructors; GC; `AutoCloseable` + try-with-resources. |
| Exceptions | `try`/`catch`/`throw`; exception specifications (historical); no checked exceptions by default. | Checked and unchecked exceptions; `throws` clause; try-with-resources; suppressed exceptions. |
| Access | `public`, `private`, `protected`, `friend`. | `public`, `private`, `protected`, package-private; no `friend`. |
| Namespaces | `namespace`. | Packages. |
| Strings | `std::string`, `const char*`. | `String` (immutable), `StringBuilder`. |
| Arrays | Raw arrays; `std::vector`. | Arrays with bounds checks; `ArrayList`/`List`. |
| Constants | `const`, `constexpr`, `const` member functions. | `final`, `static final`; no const member functions. |
| Compilation | Headers, source files, linker. | Packages, `.java` files, `javac`, class files, JVM. |
| Inline | `inline` keyword. | JIT decides; no keyword. |
| Preprocessor | `#include`, `#define`, macros. | No preprocessor; use imports and constants. |
| `struct`/`union` | Value types; unions. | Classes/records; no unions. |
| `goto` | Available (discouraged). | Reserved but not used. |

## Topics with no direct Java equivalent

These are still explained in the project documents and, where useful, in small
`labs/` programs:

- Pointer arithmetic and pointers-to-pointers.
- Manual `delete` and destructors.
- `friend` functions/classes.
- Operator overloading (unary and binary).
- Multiple class inheritance, virtual base classes, and the C++ diamond
  problem. Java's interface default-method conflict is the closest practice.
- Non-type template parameters, `typename`, and `export`.
- C++ exception specifications.
- `inline`, header files, and the preprocessor.

For each, the important skill is being able to explain:
1. what the C++ feature does;
2. why Java does not provide it;
3. what Java design is used instead;
4. the trade-offs.
