# Project Map — MiniJSON

This document is the blueprint. It lists the packages, files, responsibilities,
and the order in which we will build them. Do not create every file at once.
Create only the files for the current phase.

## Architecture

MiniJSON is split into layers. Each layer depends only on the layers below it.

```text
┌─────────────────────────────────────────────┐
│ app        Main, ReportWriter               │  command line, demo, reports
├─────────────────────────────────────────────┤
│ config     ConfigService                    │  load/save AppConfig
├─────────────────────────────────────────────┤
│ mapper     JsonAdapter, JsonMapper          │  Java object <-> JsonValue
│ adapter    PersonAdapter, AddressAdapter... │  concrete mapping rules
├─────────────────────────────────────────────┤
│ io         JsonIO                           │  Path/Reader/Writer helpers
├─────────────────────────────────────────────┤
│ parser     JsonParser, JsonTokenizer, Token │  JSON text -> JsonValue
│ writer     JsonWriter                       │  JsonValue -> JSON text
├─────────────────────────────────────────────┤
│ core       JsonValue and subclasses         │  the object tree
│ exception  JsonException and subclasses     │  error types
└─────────────────────────────────────────────┘
```

`core` and `exception` are the foundation. The parser and writer know about
them; they do not know about the mapper or the app.

## Planned source tree

```text
src/main/java/com/minijson/
├── app/
│   ├── Main.java                 # CLI entry point; command dispatch
│   └── ReportWriter.java         # optional: PrintWriter report of a JSON tree
├── adapter/
│   ├── AddressAdapter.java       # Address <-> JsonObject
│   ├── PersonAdapter.java        # Person <-> JsonObject
│   └── AppConfigAdapter.java     # AppConfig <-> JsonObject
├── config/
│   └── ConfigService.java        # load/save AppConfig through JsonIO + mapper
├── core/
│   ├── JsonType.java             # enum: OBJECT, ARRAY, STRING, NUMBER, BOOLEAN, NULL
│   ├── JsonValue.java            # abstract base of the JSON tree
│   ├── JsonPrimitive.java        # abstract base of scalar values
│   ├── JsonContainer.java        # abstract base of array/object
│   ├── JsonString.java
│   ├── JsonNumber.java
│   ├── JsonBoolean.java
│   ├── JsonNull.java
│   ├── JsonArray.java
│   └── JsonObject.java
├── exception/
│   ├── JsonException.java        # abstract checked base exception
│   ├── JsonParseException.java   # malformed JSON, line/column/index
│   ├── JsonMappingException.java # object <-> JSON mapping failure
│   └── JsonFileException.java    # file I/O failure, wraps IOException
├── io/
│   └── JsonIO.java               # overloaded read/write methods
├── mapper/
│   ├── JsonAdapter.java          # generic interface: T <-> JsonValue
│   └── JsonMapper.java           # registry + generic serialize/deserialize
├── model/
│   ├── Address.java              # plain Java object with validation
│   ├── Person.java               # plain Java object with nested Address
│   └── AppConfig.java            # configuration object
├── parser/
│   ├── JsonParser.java           # recursive-descent parser
│   ├── JsonTokenizer.java        # character reader -> tokens
│   ├── Token.java                # token data (package-private)
│   └── TokenType.java            # token categories
├── writer/
│   └── JsonWriter.java           # compact/pretty JSON output
└── labs/                         # optional concept demonstrations
    ├── BindingLab.java           # static vs dynamic binding
    ├── DiamondLab.java           # multiple inheritance through interfaces
    ├── ExceptionLab.java         # divide by zero, multi-catch, rethrow
    └── GenericsLab.java          # generic class/method experiments
```

## Planned test tree

```text
src/test/java/com/minijson/test/
├── TestRunner.java               # tiny main-based test runner
├── Assert.java                   # assertion helpers
├── CoreTest.java
├── WriterTest.java
├── ParserTest.java
├── MapperTest.java
├── IoTest.java
├── ConfigTest.java
└── CliTest.java
```

The regression suites cover core values, writing, parsing, file I/O, mapping,
configuration, and CLI behavior. The test matrix is in
`docs/PHASE_08_TESTING_POLISH.md`.

## File responsibilities and build order

### Phase 0 — Setup

| File | Responsibility |
|---|---|
| `app/Main.java` | Entry point. For now only prints a welcome message and the command-line arguments. |
| `README.md` | Project overview and commands. Already created. |

### Phase 1 — Core scalar values

| File | Responsibility |
|---|---|
| `core/JsonType.java` | Enum of the six JSON value types. |
| `core/JsonValue.java` | Abstract base: type, write to a writer, compact string output, equality contract. |
| `core/JsonPrimitive.java` | Abstract base for scalars; stores the primitive type. |
| `core/JsonString.java` | Immutable JSON string. |
| `core/JsonNumber.java` | Immutable JSON number backed by `BigDecimal`. |
| `core/JsonBoolean.java` | Immutable boolean; two shared constants. |
| `core/JsonNull.java` | Singleton JSON null value. |
| `writer/JsonWriter.java` | Minimal compact writer for scalars; escaping; later extended for containers and pretty output. |

### Phase 2 — Containers and nesting

| File | Responsibility |
|---|---|
| `core/JsonContainer.java` | Abstract base for arrays and objects; `size()` and `isEmpty()`. |
| `core/JsonArray.java` | Ordered list of `JsonValue`; implements `Iterable<JsonValue>`. |
| `core/JsonObject.java` | Insertion-ordered map from `String` to `JsonValue`; implements `Iterable<Map.Entry<String, JsonValue>>`. |
| `writer/JsonWriter.java` | Extend with `beginObject`, `endObject`, `beginArray`, `endArray`, `name`. |

### Phase 3 — Exceptions and tokenizer

| File | Responsibility |
|---|---|
| `exception/JsonException.java` | Abstract checked base exception. |
| `exception/JsonParseException.java` | Syntax error with line, column, and character index. |
| `exception/JsonMappingException.java` | Object mapping error. |
| `exception/JsonFileException.java` | File I/O error; wraps an `IOException` as its cause. |
| `parser/TokenType.java` | Token categories, including punctuation. |
| `parser/Token.java` | Immutable token: type, text, line, column, index. |
| `parser/JsonTokenizer.java` | Reads characters, skips whitespace, scans strings/numbers/literals, reports positions. |

### Phase 4 — Parser

| File | Responsibility |
|---|---|
| `parser/JsonParser.java` | Recursive-descent parser. Overloaded `parse(String)`, `parse(Reader)`, `parse(Path)`. Enforces strict JSON and a maximum depth. |

### Phase 5 — Pretty writer and streams

| File | Responsibility |
|---|---|
| `writer/JsonWriter.java` | Add pretty-printing state, indentation, and state validation. |
| `io/JsonIO.java` | Overloaded `read`/`write` helpers for `String`, `Reader`, `Writer`, and `Path`; uses UTF-8 and try-with-resources. |
| `core/JsonValue.java` | Add `toPrettyJson()` using the pretty writer. |

### Phase 6 — Generic mapping

| File | Responsibility |
|---|---|
| `mapper/JsonAdapter.java` | Generic interface with `toJson(T)` and `fromJson(JsonValue)`. |
| `mapper/JsonMapper.java` | Registry of adapters; generic `toJson`, `fromJson`, array helpers. |
| `model/Address.java` | Nested address object with validation. |
| `model/Person.java` | Person object with a nested `Address` and a list of hobbies. |
| `adapter/AddressAdapter.java` | Maps `Address` to/from a JSON object. |
| `adapter/PersonAdapter.java` | Maps `Person` to/from a JSON object; composes `AddressAdapter`. |

### Phase 7 — Config and CLI

| File | Responsibility |
|---|---|
| `model/AppConfig.java` | Configuration data: theme, font size, auto-save, recent files. |
| `adapter/AppConfigAdapter.java` | Maps `AppConfig` to/from a JSON object. |
| `config/ConfigService.java` | Loads and saves `AppConfig` using `JsonIO` and `JsonMapper`. |
| `app/Main.java` | Commands: `demo`, `validate`, `pretty`, `compact`, `load-config`, `save-config`, `report`, `help`. |
| `app/ReportWriter.java` | Optional: writes a human-readable report with `PrintWriter`. |

### Phase 8 — Tests and hardening

| File | Responsibility |
|---|---|
| `test/TestRunner.java` | Runs test methods and reports pass/fail counts. |
| `test/Assert.java` | `assertEquals`, `assertTrue`, `assertThrows`, etc. |
| `test/*.java` | Unit and integration tests from the test plan. |

### Phase 9 — Polish

- Javadoc on every public class and method.
- A class diagram in `docs/DESIGN.md`.
- A README section with real examples.
- A final review of exception messages, null handling, and resource ownership.

## Dependency rules

1. `core` must not import `parser`, `mapper`, `config`, or `app`.
2. `writer` may import `core` only for types it needs; it should not parse.
3. `parser` may import `core` and `exception`.
4. `io` may import `core`, `parser`, `writer`, and `exception`.
5. `mapper` may import `core` and `exception`.
6. `adapter` may import `core`, `exception`, `mapper`, and `model`.
7. `config` may import `io`, `mapper`, `adapter`, `model`, and `exception`.
8. `app` may import everything.
9. No layer should reach into another layer's private state. Use public methods.

## Naming conventions

- Classes: `PascalCase` (`JsonObject`, `JsonParser`).
- Methods and variables: `camelCase` (`parseValue`, `fontSize`).
- Constants: `UPPER_SNAKE_CASE` (`MAX_DEPTH`, `INSTANCE`).
- Packages: lowercase (`com.minijson.core`).
- One public top-level class per file; the file name must match the class name.
- Use `final` for immutable scalar classes and for fields that never change.
- Use `@Override` on every overridden method.

## Requirement-to-file map

| Project requirement | Where it is implemented |
|---|---|
| Parse JSON text dynamically | `parser/JsonParser`, `parser/JsonTokenizer` |
| Serialize C++-style objects / Java objects to JSON | `mapper/JsonAdapter`, `mapper/JsonMapper`, `adapter/*` |
| Templates / generics | `JsonAdapter<T>`, generic methods in `JsonMapper` |
| Exception handling and multiple catching | `exception/*`, `JsonParser`, `JsonIO`, `Main` |
| Files and streams | `io/JsonIO`, `config/ConfigService`, `app/Main` |
| Overloaded extraction/insertion equivalents | overloaded `parse` and `read`/`write` methods |
| Abstract base class and derived classes | `core/JsonValue` and its subclasses |
| Virtual destructor / cleanup | Java GC plus try-with-resources and `AutoCloseable` streams |
| Inheritance and polymorphism | `JsonValue` hierarchy and `write` dispatch |
| Java OOP features | every package; especially access modifiers, interfaces, `extends`, `super`, exceptions |
