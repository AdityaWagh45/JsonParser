# MiniJSON

MiniJSON is a small JSON library and command-line application written in Java 17. It parses strict JSON into a typed object tree, serializes compact or indented JSON, reads and writes UTF-8 files, and maps Java models through generic adapters.

## Features

- JSON scalar values, ordered arrays and objects, and nested structures.
- Compact and two-space pretty serialization with correct string escaping.
- Strict recursive-descent parsing with line, column, and character-index errors.
- UTF-8 `Reader`/`Writer` and `Path` helpers with explicit resource ownership.
- Generic adapters and mapper for `Person`, `Address`, and `AppConfig`.
- A CLI for demos, validation, formatting, and configuration load/save.
- A no-dependency regression test harness.
- A React companion UI for JSON-to-Java and Java-to-JSON conversion.

## Requirements

- Java 17 or newer.
- Node.js 20.19+ or 22.12+ and npm for the optional web UI.
- PowerShell commands below are run from the repository root.

## Build

Compile the application:

```powershell
$sources = Get-ChildItem -Recurse -Filter *.java src\main\java | ForEach-Object { $_.FullName }
New-Item -ItemType Directory -Force out\main | Out-Null
javac -Xlint:all -encoding UTF-8 -d out\main $sources
```

Compile and run the test harness:

```powershell
$main = Get-ChildItem -Recurse -Filter *.java src\main\java | ForEach-Object { $_.FullName }
$test = Get-ChildItem -Recurse -Filter *.java src\test\java | ForEach-Object { $_.FullName }
New-Item -ItemType Directory -Force out\main,out\test | Out-Null
javac -Xlint:all -encoding UTF-8 -d out\main $main
if ($LASTEXITCODE -ne 0) { throw "Main compilation failed" }
javac -Xlint:all -encoding UTF-8 -d out\test -cp out\main $test
if ($LASTEXITCODE -ne 0) { throw "Test compilation failed" }
java -cp "out\main;out\test" com.minijson.test.TestRunner
```

The test runner exits with code 1 if any suite fails. A successful run ends with `7 passed, 0 failed`.

## Web UI (MiniJSON Studio)

The `web/` directory contains a browser-based converter built with React, TypeScript, and Vite. It is a companion tool for quickly turning JSON into Java classes or a Java DTO/record into a JSON sample. All conversion happens locally in the browser; no server is required.

Run it from the repository root:

```powershell
cd web
npm install
npm run dev
```

Vite serves the app at `http://localhost:5173`.

The UI supports:

- JSON to Java: nested classes, arrays of objects, key sanitization, POJO/record/public-field output, `BigDecimal` or `double`, `List<T>` or arrays, packages, and indentation.
- Java to JSON: simple classes and records, nested classes in the same file, arrays/generics, common collection and scalar types, `@JsonProperty`/`@SerializedName`, and `@JsonIgnore`.
- Drag-and-drop files, live preview, diagnostics, copy, and download.

Build and test the UI:

```powershell
cd web
npm run build
npm test
```

The production build is written to `web/dist/`. See [web/README.md](web/README.md) for supported Java constructs, deployment notes, and the TypeScript layout.

The Java-to-JSON mode is a lightweight source reader for DTO-shaped code, not a full Java parser. Methods, constructors, and logic are ignored. If a field references a type that is not declared in the pasted source, the sample uses `null` and reports a warning. The Java library remains the source of truth for production parsing and serialization.

## Run the CLI

```powershell
java -cp out\main com.minijson.app.Main help
java -cp out\main com.minijson.app.Main demo
java -cp out\main com.minijson.app.Main validate data\config.json
java -cp out\main com.minijson.app.Main pretty data\person.json
java -cp out\main com.minijson.app.Main compact data\array.json
java -cp out\main com.minijson.app.Main load-config data\config.json
java -cp out\main com.minijson.app.Main save-config out\config.json
java -cp out\main com.minijson.app.Main load-config out\config.json
```

CLI exit codes: `0` for success, `1` for invalid data or I/O errors, and `2` for usage errors. `save-config` overwrites its target, so pass an explicit path if you do not intend to replace `data\config.json`.

The `demo` command prints the mapped person and confirms the round-trip:

```text
{
  "name": "Ada Lovelace",
  "age": 36,
  "email": "ada@example.com",
  "address": {
    "street": "12 Analytical Engine Way",
    "city": "London",
    "zip": "N1"
  },
  "hobbies": [
    "mathematics",
    "programming"
  ]
}
Round-trip equal: true
```

Example validation:

```text
Valid JSON: OBJECT
Size: 4
```

`pretty data\config.json` prints:

```json
{
  "theme": "dark",
  "fontSize": 14,
  "autoSave": true,
  "recentFiles": [
    "notes.txt",
    "todo.md"
  ]
}
```

`compact` emits JSON without formatting whitespace. `load-config data\config.json` prints:

```text
theme=dark
fontSize=14
autoSave=true
recentFiles=[notes.txt, todo.md]
```

Invalid input and missing files print a concise error to standard error without a stack trace. Check `$LASTEXITCODE` after each command in PowerShell.

## Project structure

| Package / directory | Responsibility |
|---|---|
| `core` | `JsonValue` hierarchy, scalar values, arrays and objects |
| `writer` | Compact and pretty JSON serialization |
| `parser` | Tokenizer and recursive-descent parser |
| `io` | UTF-8 file and caller-owned stream helpers |
| `exception` | Checked parse, mapping and file exceptions |
| `mapper` | Generic adapters, registry and mapping validation |
| `model` | Immutable `Person`, `Address` and `AppConfig` values |
| `adapter` | Model-specific serialization rules |
| `config` | Configuration persistence service |
| `app` | CLI command dispatch |
| `test` | Main-based regression suites |
| `web/` | React/TypeScript companion studio (independent static app) |

## Design overview

`JsonValue` is the abstract base for primitives and containers. Each value writes itself through `JsonWriter`; this keeps the model tree independent from text parsing. `JsonParser` uses `JsonTokenizer` to create the tree from strict JSON text. `JsonMapper` selects a typed `JsonAdapter` from its registry to convert models to and from that tree. See [DESIGN.md](docs/DESIGN.md) for the class diagram, grammar, error hierarchy and data flow.

The project practices Java equivalents of topics in the C++-oriented syllabus. See [SYLLABUS_MAP.md](docs/SYLLABUS_MAP.md).

## Limitations and decisions

- Adapter lookup uses the exact runtime class; superclass adapter lookup is not implemented.
- Comments, single quotes and trailing commas are rejected.
- Duplicate object keys use the last value.
- Parsing builds the whole value tree; there is no streaming/event parser.
- `JsonIO.write(value, path)` expects the target's parent directory to exist.
- `ConfigService.loadOrDefault()` supplies defaults only when the file is absent; malformed or unreadable files remain errors.
- `AppConfig.defaultConfig()` uses theme `light`, font size `14`, auto-save enabled, and no recent files.

## Learning journal

Use the [learning journal](docs/LEARNING_JOURNAL.md) to record your own notes and answers to the concept-defense questions.
