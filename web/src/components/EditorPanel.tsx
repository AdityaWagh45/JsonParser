import {
  useRef,
  useState,
  type DragEvent,
  type KeyboardEvent as ReactKeyboardEvent,
} from "react";
import { Icon } from "./Icons";
import type { ConversionMode } from "../lib/types";

interface EditorPanelProps {
  mode: ConversionMode;
  value: string;
  fileName: string | null;
  onChange: (value: string) => void;
  onFile: (file: File) => void;
  onSample: () => void;
  onClear: () => void;
}

export function EditorPanel({
  mode,
  value,
  fileName,
  onChange,
  onFile,
  onSample,
  onClear,
}: EditorPanelProps) {
  const fileInputRef = useRef<HTMLInputElement>(null);
  const dragDepth = useRef(0);
  const [isDragging, setIsDragging] = useState(false);

  const isJson = mode === "json-to-java";
  const lines = value ? value.split(/\r\n|\r|\n/).length : 0;

  const handleFile = (files: FileList | null) => {
    const file = files?.[0];
    if (file) onFile(file);
  };

  const handleDrop = (event: DragEvent<HTMLDivElement>) => {
    event.preventDefault();
    dragDepth.current = 0;
    setIsDragging(false);
    handleFile(event.dataTransfer.files);
  };

  const handleDragEnter = (event: DragEvent<HTMLDivElement>) => {
    event.preventDefault();
    dragDepth.current += 1;
    setIsDragging(true);
  };

  const handleDragLeave = (event: DragEvent<HTMLDivElement>) => {
    event.preventDefault();
    dragDepth.current -= 1;
    if (dragDepth.current <= 0) {
      dragDepth.current = 0;
      setIsDragging(false);
    }
  };

  const handleKeyDown = (event: ReactKeyboardEvent<HTMLTextAreaElement>) => {
    if (event.key !== "Tab") return;
    event.preventDefault();
    const target = event.currentTarget;
    const start = target.selectionStart;
    const end = target.selectionEnd;
    const next = `${value.slice(0, start)}  ${value.slice(end)}`;
    onChange(next);
    requestAnimationFrame(() => {
      target.selectionStart = start + 2;
      target.selectionEnd = start + 2;
    });
  };

  return (
    <section
      className={`panel editor-panel${isDragging ? " is-dragging" : ""}`}
      onDragEnter={handleDragEnter}
      onDragLeave={handleDragLeave}
      onDragOver={(event) => event.preventDefault()}
      onDrop={handleDrop}
    >
      <div className="panel-header">
        <div className="panel-title-group">
          <span className="panel-icon">
            <Icon name={isJson ? "braces" : "file"} size={18} />
          </span>
          <div>
            <div className="panel-title">{isJson ? "JSON input" : "Java source"}</div>
            <div className="panel-subtitle">
              {isJson
                ? "Paste JSON or drop a .json file"
                : "Paste a DTO or record, or drop a .java file"}
            </div>
          </div>
        </div>

        <div className="panel-actions">
          <button className="button button-ghost button-small" onClick={onSample} type="button">
            <Icon name="spark" size={15} />
            Sample
          </button>
          <button
            className="button button-ghost button-small"
            onClick={() => fileInputRef.current?.click()}
            type="button"
          >
            <Icon name="upload" size={15} />
            Upload
          </button>
          <button
            aria-label="Clear input"
            className="icon-button"
            disabled={!value}
            onClick={onClear}
            title="Clear input"
            type="button"
          >
            <Icon name="trash" size={16} />
          </button>
          <input
            ref={fileInputRef}
            accept=".json,.java,.txt,application/json,text/plain,text/x-java-source"
            className="visually-hidden"
            onChange={(event) => {
              handleFile(event.target.files);
              event.target.value = "";
            }}
            type="file"
          />
        </div>
      </div>

      <div className="editor-shell">
        <textarea
          aria-label={isJson ? "JSON input" : "Java source input"}
          autoCapitalize="off"
          autoCorrect="off"
          className="code-textarea"
          onChange={(event) => onChange(event.target.value)}
          onKeyDown={handleKeyDown}
          placeholder={
            isJson
              ? '{\n  "name": "Ada",\n  "age": 36\n}'
              : "public class Person {\n    private String name;\n}"
          }
          spellCheck={false}
          value={value}
          wrap="off"
        />
        {isDragging ? (
          <div className="drop-overlay">
            <span className="drop-overlay-icon">
              <Icon name="upload" size={26} />
            </span>
            <strong>Drop file to load</strong>
            <span>JSON and Java files are supported</span>
          </div>
        ) : null}
      </div>

      <div className="panel-footer">
        <div className="footer-meta">
          {fileName ? (
            <span className="file-chip" title={fileName}>
              <Icon name="file" size={13} />
              {fileName}
            </span>
          ) : (
            <span className="muted-label">No file loaded</span>
          )}
          <span className="footer-divider" />
          <span>{lines} lines</span>
          <span>{value.length.toLocaleString()} characters</span>
        </div>
        <span className="footer-hint">Drop a file anywhere in this panel</span>
      </div>
    </section>
  );
}
