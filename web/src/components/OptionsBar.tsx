import type {
  CollectionType,
  ConversionMode,
  IndentSize,
  JavaStyle,
  JavaToJsonOptions,
  JsonToJavaOptions,
  NumberType,
} from "../lib/types";

interface OptionsBarProps {
  mode: ConversionMode;
  jsonOptions: JsonToJavaOptions;
  javaOptions: JavaToJsonOptions;
  javaClassNames: string[];
  onJsonChange: (patch: Partial<JsonToJavaOptions>) => void;
  onJavaChange: (patch: Partial<JavaToJsonOptions>) => void;
}

interface ToggleProps {
  checked: boolean;
  label: string;
  description: string;
  onChange: (checked: boolean) => void;
}

function Toggle({ checked, label, description, onChange }: ToggleProps) {
  return (
    <label className="toggle-field">
      <span className="toggle-copy">
        <span className="option-label">{label}</span>
        <span className="option-description">{description}</span>
      </span>
      <span className={`toggle${checked ? " is-on" : ""}`}>
        <input
          checked={checked}
          onChange={(event) => onChange(event.target.checked)}
          type="checkbox"
        />
        <span className="toggle-track">
          <span className="toggle-thumb" />
        </span>
      </span>
    </label>
  );
}

export function OptionsBar({
  mode,
  jsonOptions,
  javaOptions,
  javaClassNames,
  onJsonChange,
  onJavaChange,
}: OptionsBarProps) {
  const isJsonToJava = mode === "json-to-java";

  return (
    <section className="options-bar" aria-label="Conversion options">
      <div className="options-heading">
        <span className="options-kicker">
          <span className="live-dot" />
          Live conversion
        </span>
        <span className="options-title">
          {isJsonToJava ? "Java output settings" : "JSON output settings"}
        </span>
      </div>

      {isJsonToJava ? (
        <div className="options-grid">
          <label className="option-control">
            <span className="option-label">Class name</span>
            <input
              className="text-input"
              onChange={(event) => onJsonChange({ className: event.target.value })}
              spellCheck={false}
              value={jsonOptions.className}
            />
          </label>

          <label className="option-control option-control-wide">
            <span className="option-label">Package</span>
            <input
              className="text-input"
              onChange={(event) => onJsonChange({ packageName: event.target.value })}
              spellCheck={false}
              value={jsonOptions.packageName}
            />
          </label>

          <label className="option-control">
            <span className="option-label">Style</span>
            <select
              className="select-input"
              onChange={(event) =>
                onJsonChange({ style: event.target.value as JavaStyle })
              }
              value={jsonOptions.style}
            >
              <option value="pojo">POJO with getters</option>
              <option value="record">Java record</option>
              <option value="public-fields">Public fields</option>
            </select>
          </label>

          <label className="option-control">
            <span className="option-label">Numbers</span>
            <select
              className="select-input"
              onChange={(event) =>
                onJsonChange({ numberType: event.target.value as NumberType })
              }
              value={jsonOptions.numberType}
            >
              <option value="BigDecimal">BigDecimal</option>
              <option value="double">double</option>
            </select>
          </label>

          <label className="option-control">
            <span className="option-label">Collections</span>
            <select
              className="select-input"
              onChange={(event) =>
                onJsonChange({
                  collectionType: event.target.value as CollectionType,
                })
              }
              value={jsonOptions.collectionType}
            >
              <option value="list">List&lt;T&gt;</option>
              <option value="array">T[]</option>
            </select>
          </label>

          <label className="option-control">
            <span className="option-label">Indent</span>
            <select
              className="select-input"
              onChange={(event) =>
                onJsonChange({ indent: Number(event.target.value) as IndentSize })
              }
              value={jsonOptions.indent}
            >
              <option value={2}>2 spaces</option>
              <option value={4}>4 spaces</option>
            </select>
          </label>
        </div>
      ) : (
        <div className="options-grid options-grid-java">
          <label className="option-control">
            <span className="option-label">Root class</span>
            <select
              className="select-input"
              disabled={javaClassNames.length === 0}
              onChange={(event) =>
                onJavaChange({ rootClass: event.target.value })
              }
              value={javaOptions.rootClass}
            >
              <option value="">Auto — first class</option>
              {javaClassNames.map((name) => (
                <option key={name} value={name}>
                  {name}
                </option>
              ))}
            </select>
          </label>

          <label className="option-control">
            <span className="option-label">Indent</span>
            <select
              className="select-input"
              onChange={(event) =>
                onJavaChange({ indent: Number(event.target.value) as IndentSize })
              }
              value={javaOptions.indent}
            >
              <option value={2}>2 spaces</option>
              <option value={4}>4 spaces</option>
            </select>
          </label>

          <div className="options-toggles">
            <Toggle
              checked={javaOptions.includeNulls}
              description="Show unresolved fields as null"
              label="Include nulls"
              onChange={(checked) => onJavaChange({ includeNulls: checked })}
            />
            <Toggle
              checked={javaOptions.sampleArrays}
              description="Add one item so nested shapes are visible"
              label="Sample arrays"
              onChange={(checked) => onJavaChange({ sampleArrays: checked })}
            />
            <Toggle
              checked={javaOptions.useJsonProperty}
              description="Use @JsonProperty / @SerializedName names"
              label="Annotation names"
              onChange={(checked) => onJavaChange({ useJsonProperty: checked })}
            />
          </div>
        </div>
      )}
    </section>
  );
}
