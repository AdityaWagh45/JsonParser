# Phase 0 — Setup and First Program

**Goal:** create the project structure, write a tiny `Main` class, and prove
that you can compile and run Java from this folder.

**Time:** 30–60 minutes.

---

## Concepts you are practicing

- **Package:** a namespace for related classes. Our root package is
  `com.minijson`. A package maps to a folder path:
  `com.minijson.app` → `src/main/java/com/minijson/app`.
- **Class:** a blueprint. `Main` is a class.
- **`main` method:** the JVM entry point. Its exact signature is
  `public static void main(String[] args)`.
- **`String[] args`:** an array of command-line arguments. We will use it later
  for commands such as `validate data/config.json`.
- **Access modifiers:** `public` makes the class/method visible to the JVM;
  `private` hides the constructor so nobody creates a `Main` object.
- **`static`:** `main` belongs to the class, not to an instance.
- **Compilation vs execution:** `javac` turns `.java` source into `.class`
  bytecode; `java` starts the JVM and runs a class.

---

## Step 1 — Create the folders

From `A:\OOP_CP`, create:

```text
src/main/java/com/minijson/app
src/main/java/com/minijson/core
src/main/java/com/minijson/writer
src/main/java/com/minijson/parser
src/main/java/com/minijson/exception
src/main/java/com/minijson/io
src/main/java/com/minijson/mapper
src/main/java/com/minijson/model
src/main/java/com/minijson/adapter
src/main/java/com/minijson/config
src/main/java/com/minijson/labs
src/test/java/com/minijson/test
data
out
```

You can use File Explorer or PowerShell:

```powershell
New-Item -ItemType Directory -Force -Path `
  src/main/java/com/minijson/app, `
  src/main/java/com/minijson/core, `
  src/main/java/com/minijson/writer, `
  src/main/java/com/minijson/parser, `
  src/main/java/com/minijson/exception, `
  src/main/java/com/minijson/io, `
  src/main/java/com/minijson/mapper, `
  src/main/java/com/minijson/model, `
  src/main/java/com/minijson/adapter, `
  src/main/java/com/minijson/config, `
  src/main/java/com/minijson/labs, `
  src/test/java/com/minijson/test, `
  data, out
```

The `out` folder is generated output. Never edit files there.

---

## Step 2 — Create `Main.java`

Create this file:

`src/main/java/com/minijson/app/Main.java`

Start with this skeleton and fill in the `TODO` yourself:

```java
package com.minijson.app;

public final class Main {

    private Main() {
        // Utility class: do not instantiate.
    }

    public static void main(String[] args) {
        // TODO:
        // 1. Print a welcome line containing "MiniJSON".
        // 2. Print how many command-line arguments were received.
        // 3. Print each argument on its own line with its index.
    }
}
```

Why `final` and a private constructor? `Main` is only a container for the
static entry point. Making it `final` prevents subclassing, and the private
constructor prevents accidental `new Main()`. This is a common Java idiom, not
a requirement of the JVM.

### What to write

Inside `main`, use a `for` loop over `args` and `System.out.println`. You have
already seen arrays and loops; this is a small warm-up. Do not copy a solution
from the internet. Write it, compile it, and fix the errors yourself.

---

## Step 3 — Compile

From `A:\OOP_CP`:

```powershell
$sources = Get-ChildItem -Recurse -Filter *.java src/main/java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d out/main $sources
```

If compilation succeeds, there is no output. Check that this file exists:

```text
out/main/com/minijson/app/Main.class
```

If you get an error:

- Read the **first** error only; later errors are often consequences.
- Check the file name matches the public class name exactly.
- Check the `package` line matches the folder path.
- Check for a missing semicolon or brace.
- Compile again after each fix.

---

## Step 4 — Run

```powershell
java -cp out/main com.minijson.app.Main
```

Expected shape of output:

```text
MiniJSON starting...
Command-line arguments: 0
```

Then try arguments:

```powershell
java -cp out/main com.minijson.app.Main validate data/config.json
```

Expected shape:

```text
MiniJSON starting...
Command-line arguments: 2
[0] validate
[1] data/config.json
```

The exact wording is up to you, but the argument count and values must be
correct.

---

## Step 5 — Create a `.gitignore`

If you use Git, create `.gitignore` in the project root:

```gitignore
out/
*.class
.idea/
.vscode/
*.iml
```

You do not have to initialize Git, but version control is strongly recommended
for a project of this size. If you do:

```powershell
git init
git add .
git commit -m "Phase 0: project setup"
```

---

## Checkpoint

You are done with Phase 0 when:

- [ ] The folder structure exists.
- [ ] `Main.java` compiles with no errors.
- [ ] Running the class prints a welcome message.
- [ ] Running with two arguments prints both arguments and the count.
- [ ] You can explain what `package`, `class`, `static`, `void`, and
      `String[] args` mean in the `main` signature.
- [ ] You know the difference between `javac` and `java`.

---

## Journal prompts

Write 3–5 sentences:

1. What is the purpose of a package?
2. Why is `main` `static`?
3. What does `String[] args` contain when you run the program with no
   arguments?
4. What error did you hit first, and how did you fix it?

---

## Next

Open `docs/PHASE_01_CORE_SCALARS.md`. Do not start Phase 1 until Phase 0 runs
cleanly.
