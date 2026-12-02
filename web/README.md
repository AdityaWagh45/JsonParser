# MiniJSON Studio

A browser-based companion UI for the MiniJSON Java project. It converts JSON into Java classes and turns simple Java DTOs or records back into JSON samples.

The app is built with React, TypeScript, and Vite. The conversion engine is written in TypeScript and runs entirely in the browser; there is no backend and no file upload.

## Run locally

```powershell
cd web
npm install
npm run dev
```

Vite starts at [http://localhost:5173](http://localhost:5173).

## Scripts

| Command | What it does |
|---|---|
| `npm run dev` | Start the Vite dev server |
| `npm run build` | Type-check and produce a production build in `dist/` |
| `npm run preview` | Preview the production build locally |
| `npm test` | Run the Vitest converter tests |

## Features

### JSON to Java

- Infers nested classes and arrays of objects.
- Merges repeated object shapes from arrays into one class.
- Generates one of three output styles:
  - POJO with no-arg/all-args constructors, getters, and setters.
  - Java 17 record.
  - Public-field DTO.
- Options for `BigDecimal` vs `double`, `List<T>` vs arrays, package name, class name, and indentation.
- Sanitizes JSON keys into valid Java identifiers and adds mapping comments where needed.
- Reports empty arrays, mixed value types, null-only fields, and invalid input.

### Java to JSON

- Reads simple classes and records.
- Supports nested classes declared in the same source file.
- Handles fields, record components, arrays, generics, `List`, `Set`, `Map`, `Optional`, the usual primitive types, and common date/string types.
- Honors `@JsonProperty`, `@SerializedName`, and `@JsonIgnore`.
- Skips `static` and `transient` fields, constructors, methods, and initializers.
- Lets you choose the root class and add one representative item per array.
- Produces a clearly marked sample, using `null` for unresolved types.

### UI

- Drag-and-drop `.json`, `.java`, and `.txt` files.
- Paste and edit text directly.
- Live preview after every edit.
- Copy and download output with one click.
- Light/dark themes, responsive layout, and diagnostics with line numbers when available.
- All processing happens locally; no account or server is needed.

## Supported Java subset

Java to JSON is intentionally a lightweight source reader, not a full Java compiler. It is designed for DTO-shaped source: fields, record components, and annotations. Methods and constructors are skipped, not executed.

It does not resolve types from other files or external dependencies. If a field references a class that is not declared in the pasted source, the sample uses `null` and shows a warning. Add the referenced class to the same source file or use a nested class to resolve it.

JSON to Java uses `JSON.parse`, so extremely large JSON numbers are limited by JavaScript number precision. The generated `BigDecimal` option avoids further precision loss in the generated Java type, but the original number has already passed through the browser's JSON parser.

## Project layout

```text
web/
├─ index.html
├─ package.json
├─ vite.config.ts
├─ tsconfig.json
└─ src/
   ├─ App.tsx
   ├─ main.tsx
   ├─ styles.css
   ├─ components/
   │  ├─ EditorPanel.tsx
   │  ├─ Icons.tsx
   │  ├─ ModeTabs.tsx
   │  ├─ OptionsBar.tsx
   │  └─ OutputPanel.tsx
   ├─ data/samples.ts
   └─ lib/
      ├─ javaLexer.ts
      ├─ javaToJson.ts
      ├─ jsonToJava.ts
      ├─ naming.ts
      └─ types.ts
```

## Deploying

`npm run build` creates a static `dist/` directory. Deploy it to GitHub Pages, Netlify, Vercel, or any static host.

If you deploy under a subpath such as `https://example.github.io/minijson/`, set the Vite `base` option to that path in `vite.config.ts` before building.
