import { useEffect, useMemo, useState } from "react";
import { EditorPanel } from "./components/EditorPanel";
import { Icon } from "./components/Icons";
import { ModeTabs } from "./components/ModeTabs";
import { OptionsBar } from "./components/OptionsBar";
import { OutputPanel } from "./components/OutputPanel";
import { SAMPLE_JAVA, SAMPLE_JSON } from "./data/samples";
import { javaToJson } from "./lib/javaToJson";
import { jsonToJava } from "./lib/jsonToJava";
import { toClassName } from "./lib/naming";
import {
  DEFAULT_JAVA_TO_JSON_OPTIONS,
  DEFAULT_JSON_TO_JAVA_OPTIONS,
  type ConversionMode,
  type JavaToJsonOptions,
  type JsonToJavaOptions,
} from "./lib/types";

type Theme = "light" | "dark";

function getInitialTheme(): Theme {
  const fromDocument = document.documentElement.dataset.theme;
  if (fromDocument === "light" || fromDocument === "dark") {
    return fromDocument;
  }
  try {
    const saved = window.localStorage.getItem("minijson-studio-theme");
    if (saved === "light" || saved === "dark") return saved;
  } catch {
    // Private browsing can block localStorage; the system theme is a fine fallback.
  }
  return typeof window.matchMedia === "function" &&
    window.matchMedia("(prefers-color-scheme: dark)").matches
    ? "dark"
    : "light";
}

function fallbackCopy(text: string): void {
  const textarea = document.createElement("textarea");
  textarea.value = text;
  textarea.setAttribute("readonly", "");
  textarea.style.position = "fixed";
  textarea.style.opacity = "0";
  document.body.appendChild(textarea);
  textarea.select();
  document.execCommand("copy");
  textarea.remove();
}

function looksLikeJava(source: string): boolean {
  return /\b(class|record|enum|interface)\b/.test(source);
}

function looksLikeJson(source: string): boolean {
  return /^\s*[\[{]/.test(source);
}

export default function App() {
  const [theme, setTheme] = useState<Theme>(getInitialTheme);
  const [mode, setMode] = useState<ConversionMode>("json-to-java");
  const [jsonInput, setJsonInput] = useState(SAMPLE_JSON);
  const [javaInput, setJavaInput] = useState(SAMPLE_JAVA);
  const [jsonFileName, setJsonFileName] = useState<string | null>(null);
  const [javaFileName, setJavaFileName] = useState<string | null>(null);
  const [jsonOptions, setJsonOptions] = useState<JsonToJavaOptions>(
    DEFAULT_JSON_TO_JAVA_OPTIONS,
  );
  const [javaOptions, setJavaOptions] = useState<JavaToJsonOptions>(
    DEFAULT_JAVA_TO_JSON_OPTIONS,
  );
  const [toast, setToast] = useState<string | null>(null);

  const jsonResult = useMemo(
    () => jsonToJava(jsonInput, jsonOptions),
    [jsonInput, jsonOptions],
  );
  const javaResult = useMemo(
    () => javaToJson(javaInput, javaOptions),
    [javaInput, javaOptions],
  );
  const javaClassNames = javaResult.classNames ?? [];
  const activeResult = mode === "json-to-java" ? jsonResult : javaResult;

  useEffect(() => {
    document.documentElement.dataset.theme = theme;
    try {
      window.localStorage.setItem("minijson-studio-theme", theme);
    } catch {
      // Theme persistence is optional.
    }
  }, [theme]);

  useEffect(() => {
    if (!javaOptions.rootClass) return;
    if (!javaClassNames.includes(javaOptions.rootClass)) {
      setJavaOptions((current) => ({ ...current, rootClass: "" }));
    }
  }, [javaClassNames, javaOptions.rootClass]);

  useEffect(() => {
    if (!toast) return;
    const timer = window.setTimeout(() => setToast(null), 2400);
    return () => window.clearTimeout(timer);
  }, [toast]);

  const notify = (message: string) => setToast(message);

  const handleFile = async (file: File) => {
    if (file.size > 4 * 1024 * 1024) {
      notify("That file is larger than 4 MB.");
      return;
    }

    try {
      const text = await file.text();
      const lowerName = file.name.toLowerCase();
      const jsonFile = lowerName.endsWith(".json") || looksLikeJson(text);
      const javaFile =
        lowerName.endsWith(".java") ||
        (!jsonFile && looksLikeJava(text));

      if (jsonFile) {
        setJsonInput(text);
        setJsonFileName(file.name);
        setMode("json-to-java");
        notify(`Loaded ${file.name}`);
        return;
      }

      if (javaFile) {
        setJavaInput(text);
        setJavaFileName(file.name);
        setJavaOptions((current) => ({ ...current, rootClass: "" }));
        setMode("java-to-json");
        notify(`Loaded ${file.name}`);
        return;
      }

      if (mode === "json-to-java") {
        setJsonInput(text);
        setJsonFileName(file.name);
      } else {
        setJavaInput(text);
        setJavaFileName(file.name);
        setJavaOptions((current) => ({ ...current, rootClass: "" }));
      }
      notify(`Loaded ${file.name}`);
    } catch {
      notify("That file could not be read.");
    }
  };

  const loadSample = () => {
    if (mode === "json-to-java") {
      setJsonInput(SAMPLE_JSON);
      setJsonFileName(null);
      notify("Loaded the JSON sample");
    } else {
      setJavaInput(SAMPLE_JAVA);
      setJavaFileName(null);
      setJavaOptions((current) => ({ ...current, rootClass: "" }));
      notify("Loaded the Java sample");
    }
  };

  const clearInput = () => {
    if (mode === "json-to-java") {
      setJsonInput("");
      setJsonFileName(null);
    } else {
      setJavaInput("");
      setJavaFileName(null);
      setJavaOptions((current) => ({ ...current, rootClass: "" }));
    }
  };

  const copyOutput = async () => {
    if (!activeResult.output) return;

    try {
      if (navigator.clipboard?.writeText) {
        await navigator.clipboard.writeText(activeResult.output);
      } else {
        fallbackCopy(activeResult.output);
      }
      notify("Copied to clipboard");
    } catch {
      try {
        fallbackCopy(activeResult.output);
        notify("Copied to clipboard");
      } catch {
        notify("Copy failed. Select the output and copy manually.");
      }
    }
  };

  const downloadOutput = () => {
    if (!activeResult.output) return;

    const isJava = mode === "json-to-java";
    const classPart = isJava
      ? toClassName(jsonOptions.className || "Root", "Root")
      : javaOptions.rootClass || javaClassNames[0] || "sample";
    const safeName =
      classPart.replace(/[^A-Za-z0-9._-]/g, "") || "output";
    const extension = isJava ? "java" : "json";
    const mime = isJava
      ? "text/x-java-source;charset=utf-8"
      : "application/json;charset=utf-8";
    const blob = new Blob([activeResult.output], { type: mime });
    const url = URL.createObjectURL(blob);
    const anchor = document.createElement("a");
    anchor.href = url;
    anchor.download = `${safeName}.${extension}`;
    document.body.appendChild(anchor);
    anchor.click();
    anchor.remove();
    URL.revokeObjectURL(url);
    notify(`Downloaded ${safeName}.${extension}`);
  };

  useEffect(() => {
    const handleShortcut = (event: KeyboardEvent) => {
      if (!(event.ctrlKey || event.metaKey)) return;
      if (event.key.toLowerCase() !== "s") return;
      event.preventDefault();
      downloadOutput();
    };

    window.addEventListener("keydown", handleShortcut);
    return () => window.removeEventListener("keydown", handleShortcut);
  }, [
    activeResult.output,
    javaClassNames,
    javaOptions.rootClass,
    jsonOptions.className,
    mode,
  ]);

  return (
    <div className="app-shell" id="top">
      <header className="site-header">
        <a className="brand" href="#top">
          <span className="brand-mark">
            <Icon name="braces" size={20} strokeWidth={2} />
          </span>
          <span className="brand-name">
            MiniJSON <em>Studio</em>
          </span>
        </a>

        <nav className="site-nav" aria-label="Page sections">
          <a href="#workspace">Converter</a>
          <a href="#features">Features</a>
          <a href="#about">About</a>
        </nav>

        <div className="header-actions">
          <span className="header-badge">
            <span className="live-dot" />
            Browser-only
          </span>
          <button
            aria-label={
              theme === "dark" ? "Switch to light theme" : "Switch to dark theme"
            }
            className="icon-button theme-toggle"
            onClick={() =>
              setTheme((current) => (current === "dark" ? "light" : "dark"))
            }
            title={
              theme === "dark" ? "Switch to light theme" : "Switch to dark theme"
            }
            type="button"
          >
            <Icon name={theme === "dark" ? "sun" : "moon"} size={17} />
          </button>
        </div>
      </header>

      <main>
        <section className="hero">
          <div className="hero-copy">
            <div className="eyebrow">
              <Icon name="spark" size={14} />
              MiniJSON companion
            </div>
            <h1>
              JSON in. Java out.
              <span>And back again.</span>
            </h1>
            <p className="hero-lede">
              Generate clean Java 17 classes from JSON, or turn a DTO or record
              back into a JSON sample. Pick a direction, drop a file, and see the
              result instantly.
            </p>

            <div className="hero-actions">
              <a className="button button-primary" href="#workspace">
                Start converting
                <Icon name="arrow-right" size={16} />
              </a>
              <a className="button button-secondary" href="#features">
                Explore features
              </a>
            </div>

            <div className="hero-meta">
              <span>
                <Icon name="shield" size={15} />
                Runs locally
              </span>
              <span>
                <Icon name="zap" size={15} />
                Live preview
              </span>
              <span>
                <Icon name="book" size={15} />
                Java 17 output
              </span>
            </div>
          </div>

          <div className="hero-visual" aria-hidden="true">
            <div className="hero-card">
              <div className="hero-card-bar">
                <span className="window-dots">
                  <i />
                  <i />
                  <i />
                </span>
                <span className="hero-card-label">json → java</span>
                <span className="hero-card-chip">live</span>
              </div>
              <pre className="hero-code">
                <code>
                  <span className="code-key">{"{"}</span>
                  {"\n  "}
                  <span className="code-string">"name"</span>:{" "}
                  <span className="code-string">"Ada"</span>,
                  {"\n  "}
                  <span className="code-string">"address"</span>:{" "}
                  <span className="code-key">{"{"}</span>
                  {"\n    "}
                  <span className="code-string">"city"</span>:{" "}
                  <span className="code-string">"London"</span>
                  {"\n  "}
                  <span className="code-key">{"}"}</span>
                  {"\n"}
                  <span className="code-key">{"}"}</span>
                  {"\n\n"}
                  <span className="code-keyword">public class</span>{" "}
                  <span className="code-type">Person</span> {"{"}
                  {"\n    "}
                  <span className="code-keyword">private</span>{" "}
                  <span className="code-type">Address</span> address;
                  {"\n"}
                  {"}"}
                </code>
              </pre>
              <div className="hero-card-footer">
                <span className="hero-card-check">
                  <Icon name="check" size={13} />
                  Valid Java
                </span>
                <span>2 classes · 0 warnings</span>
              </div>
            </div>
            <div className="hero-orbit hero-orbit-one" />
            <div className="hero-orbit hero-orbit-two" />
          </div>
        </section>

        <section className="workspace-section" id="workspace">
          <div className="section-heading workspace-heading">
            <div>
              <span className="section-kicker">The converter</span>
              <h2>Make the conversion</h2>
            </div>
            <ModeTabs mode={mode} onChange={setMode} />
          </div>

          <OptionsBar
            javaClassNames={javaClassNames}
            javaOptions={javaOptions}
            jsonOptions={jsonOptions}
            mode={mode}
            onJavaChange={(patch) =>
              setJavaOptions((current) => ({ ...current, ...patch }))
            }
            onJsonChange={(patch) =>
              setJsonOptions((current) => ({ ...current, ...patch }))
            }
          />

          <div className="workspace-grid">
            <EditorPanel
              fileName={mode === "json-to-java" ? jsonFileName : javaFileName}
              mode={mode}
              onChange={mode === "json-to-java" ? setJsonInput : setJavaInput}
              onClear={clearInput}
              onFile={handleFile}
              onSample={loadSample}
              value={mode === "json-to-java" ? jsonInput : javaInput}
            />
            <OutputPanel
              mode={mode}
              onCopy={copyOutput}
              onDownload={downloadOutput}
              result={activeResult}
            />
          </div>
        </section>

        <section className="features-section" id="features">
          <div className="section-heading">
            <span className="section-kicker">Under the hood</span>
            <h2>Small tool. Serious output.</h2>
            <p>
              The studio is a focused companion to MiniJSON. It handles the
              common DTO shapes without hiding the edge cases.
            </p>
          </div>

          <div className="feature-grid">
            <article className="feature-card">
              <span className="feature-icon">
                <Icon name="layers" size={21} />
              </span>
              <h3>Nested by default</h3>
              <p>
                Objects become nested static classes. Arrays of objects become
                typed lists, and repeated shapes are merged into one model.
              </p>
              <span className="feature-tag">JSON → Java</span>
            </article>

            <article className="feature-card">
              <span className="feature-icon">
                <Icon name="code" size={21} />
              </span>
              <h3>Your style, your Java</h3>
              <p>
                Choose a POJO with getters and setters, a compact record, or a
                public-field DTO. Pick BigDecimal or double, List or arrays.
              </p>
              <span className="feature-tag">Configurable output</span>
            </article>

            <article className="feature-card">
              <span className="feature-icon">
                <Icon name="swap" size={21} />
              </span>
              <h3>DTOs back to JSON</h3>
              <p>
                Read fields and record components, respect @JsonProperty and
                @JsonIgnore, and generate a sample with arrays and nested objects.
              </p>
              <span className="feature-tag">Java → JSON</span>
            </article>

            <article className="feature-card">
              <span className="feature-icon">
                <Icon name="shield" size={21} />
              </span>
              <h3>Private by design</h3>
              <p>
                No server, no account, no upload. Parsing, type inference, and
                generation all happen in the browser tab.
              </p>
              <span className="feature-tag">Runs locally</span>
            </article>
          </div>
        </section>

        <section className="about-section" id="about">
          <div className="about-card">
            <div className="about-copy">
              <span className="section-kicker">The project</span>
              <h2>Built on MiniJSON</h2>
              <p>
                MiniJSON is a dependency-free Java 17 JSON library: a strict
                recursive-descent parser, a typed object model, pretty and compact
                writers, UTF-8 file helpers, generic adapters, a mapper, a config
                service, and a regression-tested CLI.
              </p>
              <p>
                This studio extends that same idea into the browser. It is meant
                for quick scaffolding and demos, while the Java library remains
                the source of truth for parsing and serialization in your project.
              </p>
            </div>

            <div className="about-points">
              <div className="about-point">
                <span className="about-point-icon">
                  <Icon name="terminal" size={17} />
                </span>
                <div>
                  <strong>CLI stays useful</strong>
                  <span>Validate, format, load, and save from PowerShell.</span>
                </div>
              </div>
              <div className="about-point">
                <span className="about-point-icon">
                  <Icon name="book" size={17} />
                </span>
                <div>
                  <strong>Documented subset</strong>
                  <span>Simple POJOs, records, annotations, and common collections.</span>
                </div>
              </div>
              <div className="about-point">
                <span className="about-point-icon">
                  <Icon name="zap" size={17} />
                </span>
                <div>
                  <strong>Fast feedback</strong>
                  <span>Every edit updates the output; copy or download in one click.</span>
                </div>
              </div>
            </div>
          </div>
        </section>
      </main>

      <footer className="site-footer">
        <div>
          <span className="footer-brand">
            <Icon name="braces" size={15} />
            MiniJSON Studio
          </span>
          <span className="footer-copy">
            A browser companion for the MiniJSON Java project.
          </span>
        </div>
        <div className="footer-tech">
          <span>React</span>
          <span>Vite</span>
          <span>Java 17</span>
        </div>
      </footer>

      {toast ? (
        <div className="toast" role="status">
          <span className="toast-icon">
            <Icon name="check" size={15} />
          </span>
          {toast}
        </div>
      ) : null}
    </div>
  );
}
