# MiniJSON — Learn OOP by Building a JSON Library in Java

You are going to build a small JSON library from scratch. The library will:

- Parse JSON text into a tree of Java objects.
- Serialize that tree back into compact or pretty JSON.
- Read and write `.json` configuration files using streams.
- Map Java objects to JSON and back using generics and adapters.
- Demonstrate the OOP concepts from your syllabus: classes, encapsulation,
  inheritance, polymorphism, abstract classes, interfaces, exceptions,
  generics, file streams, and Java-specific OOP features.

You write the code. These documents give you the design, the order of work,
the concepts behind each class, hints, and checkpoints. Ask for a review or a
hint whenever you get stuck; do not wait until the whole project is finished.

## Environment

- Java 17 (already installed in this workspace)
- Plain `javac` and `java` — no Maven or Gradle required
- Windows PowerShell commands are used in the examples
- Source files live under `src/main/java`
- Compiled classes go under `out/main`

## Project layout

```text
OOP_CP/
├── README.md
├── docs/
│   ├── PROJECT_MAP.md
│   ├── SYLLABUS_MAP.md
│   ├── PHASE_00_SETUP.md
│   └── PHASE_01_CORE_SCALARS.md
├── data/
│   ├── config.json
│   ├── person.json
│   ├── array.json
│   └── invalid-trailing-comma.json
└── src/
    └── main/
        └── java/
            └── com/minijson/
                ├── app/
                ├── adapter/
                ├── config/
                ├── core/
                ├── exception/
                ├── io/
                ├── mapper/
                ├── model/
                ├── parser/
                └── writer/
```

The full planned file tree is in `docs/PROJECT_MAP.md`. We will create the
files milestone by milestone, not all at once.

## Milestones

| Phase | What you build | Main concepts |
|---|---|---|
| 0 | Project folders and first `Main` class | packages, `main`, compile/run, access modifiers |
| 1 | JSON scalar values and a compact writer | abstract classes, inheritance, constructors, overloading, `final`, `static`, `equals`/`hashCode` |
| 2 | JSON arrays, objects, and nested values | composition, collections, interfaces, recursion, fluent methods |
| 3 | Custom exceptions and a JSON tokenizer | exception hierarchy, checked exceptions, `throw`, `throws`, enums, state machines |
| 4 | Recursive-descent JSON parser | recursion, dynamic dispatch, error reporting, strict grammar |
| 5 | Pretty printing, file I/O, and streams | `Reader`/`Writer`, try-with-resources, `IOException`, overloaded read/write methods |
| 6 | Generic object mapping | generics, bounded type parameters, functional interfaces, adapters, type erasure |
| 7 | Config service and command-line app | composition, dependency injection, `String[] args`, `switch`, multi-catch |
| 8 | Tests and hardening | regression tests, edge cases, defensive programming |
| 9 | Documentation and polish | Javadoc, UML, README, design review |

## Build and run

From `A:\OOP_CP`:

```powershell
# Compile every Java file under src/main/java
$sources = Get-ChildItem -Recurse -Filter *.java src/main/java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d out/main $sources

# Run the main class
java -cp out/main com.minijson.app.Main

# Quick interactive experiments after compiling
jshell --class-path out/main
```

If you use VS Code or IntelliJ IDEA, open the `OOP_CP` folder and let the IDE
compile the same source tree. The commands above are the fallback.

## How to work through this

For each phase:

1. Read the phase document.
2. Write down the class responsibilities and method signatures before coding.
3. Create the Java files yourself.
4. Compile often. Fix one error at a time.
5. Run the checkpoint tests in the phase document.
6. Write a short journal entry: what you built, what confused you, what you
   would change.
7. Ask for a code review before starting the next phase.

## Important Java/C++ note

Your syllabus is mostly C++. Java has no pointers, destructors, operator
overloading, templates, or multiple class inheritance. `docs/SYLLABUS_MAP.md`
maps every syllabus topic to its Java equivalent and to the part of MiniJSON
where it appears. Where Java genuinely has no equivalent, the document explains
the C++ concept and the Java alternative.

## Current step

Start with `docs/PHASE_00_SETUP.md`, then `docs/PHASE_01_CORE_SCALARS.md`.
