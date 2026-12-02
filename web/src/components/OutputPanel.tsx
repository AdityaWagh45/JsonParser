import { Icon } from "./Icons";
import type { ConversionMode, ConversionResult, Diagnostic } from "../lib/types";

interface OutputPanelProps {
  mode: ConversionMode;
  result: ConversionResult;
  onCopy: () => void;
  onDownload: () => void;
}

function DiagnosticIcon({ level }: { level: Diagnostic["level"] }) {
  if (level === "error") return <Icon name="alert" size={15} />;
  if (level === "warning") return <Icon name="alert" size={15} />;
  return <Icon name="info" size={15} />;
}

export function OutputPanel({
  mode,
  result,
  onCopy,
  onDownload,
}: OutputPanelProps) {
  const isJava = mode === "json-to-java";
  const hasOutput = result.output.trim().length > 0;
  const hasErrors = result.diagnostics.some(
    (diagnostic) => diagnostic.level === "error",
  );
  const codeLines = result.output
    .split(/\r\n|\r|\n/)
    .filter((line, index, all) => !(index === all.length - 1 && line === ""));

  return (
    <section className="panel output-panel">
      <div className="panel-header">
        <div className="panel-title-group">
          <span className="panel-icon panel-icon-output">
            <Icon name={isJava ? "code" : "braces"} size={18} />
          </span>
          <div>
            <div className="panel-title">
              {isJava ? "Generated Java" : "Generated JSON"}
            </div>
            <div className="panel-subtitle">
              {isJava
                ? "One file with nested static classes"
                : "A JSON sample from your Java fields"}
            </div>
          </div>
        </div>

        <div className="panel-actions">
          <button
            className="button button-ghost button-small"
            disabled={!hasOutput}
            onClick={onCopy}
            type="button"
          >
            <Icon name="copy" size={15} />
            Copy
          </button>
          <button
            className="button button-primary button-small"
            disabled={!hasOutput}
            onClick={onDownload}
            type="button"
          >
            <Icon name="download" size={15} />
            Download .{isJava ? "java" : "json"}
          </button>
        </div>
      </div>

      <div className={`output-body${hasErrors ? " has-errors" : ""}`}>
        <div className="diagnostics-area" aria-live="polite">
          {result.diagnostics.length === 0 ? (
            <div className="status-pill success">
              <Icon name="check" size={14} />
              No issues found
            </div>
          ) : (
            <ul className="diagnostics">
              {result.diagnostics.map((diagnostic, index) => (
                <li
                  className={`diagnostic diagnostic-${diagnostic.level}`}
                  key={`${diagnostic.level}-${index}-${diagnostic.message}`}
                >
                  <span className="diagnostic-icon">
                    <DiagnosticIcon level={diagnostic.level} />
                  </span>
                  <span className="diagnostic-message">
                    {diagnostic.message}
                    {diagnostic.line ? (
                      <span className="diagnostic-location">
                        Line {diagnostic.line}
                        {diagnostic.column ? `, column ${diagnostic.column}` : ""}
                      </span>
                    ) : null}
                  </span>
                </li>
              ))}
            </ul>
          )}
        </div>

        <div className="code-frame">
          {hasOutput ? (
            <div className="code-view" role="region" aria-label="Conversion output">
              {codeLines.map((line, index) => (
                <div className="code-line" key={`${index}-${line}`}>
                  <span className="code-line-number">{index + 1}</span>
                  <span className="code-line-text">{line || " "}</span>
                </div>
              ))}
            </div>
          ) : (
            <div className="empty-output">
              <span className="empty-output-icon">
                <Icon name={hasErrors ? "alert" : "file"} size={28} />
              </span>
              <strong>
                {hasErrors ? "Fix the input to continue" : "Output will appear here"}
              </strong>
              <span>
                {hasErrors
                  ? "Check the diagnostics above, then try again."
                  : "Start typing or load a sample to see live results."}
              </span>
            </div>
          )}
        </div>
      </div>

      <div className="panel-footer output-footer">
        <div className="footer-meta">
          <span className="language-chip">{isJava ? "Java 17" : "JSON"}</span>
          <span className="footer-divider" />
          <span>{result.stats.classes ?? 0} classes</span>
          <span>{result.stats.fields ?? 0} fields</span>
        </div>
        <div className="footer-meta">
          <span>{result.stats.lines ?? 0} lines</span>
          <span>{(result.stats.characters ?? 0).toLocaleString()} characters</span>
        </div>
      </div>
    </section>
  );
}
