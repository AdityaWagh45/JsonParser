import { Icon } from "./Icons";
import type { ConversionMode } from "../lib/types";

interface ModeTabsProps {
  mode: ConversionMode;
  onChange: (mode: ConversionMode) => void;
}

const modes: Array<{
  id: ConversionMode;
  label: string;
  hint: string;
  icon: "code" | "swap";
}> = [
  {
    id: "json-to-java",
    label: "JSON to Java",
    hint: "Generate classes, records, or DTOs",
    icon: "code",
  },
  {
    id: "java-to-json",
    label: "Java to JSON",
    hint: "Turn a DTO into a JSON sample",
    icon: "swap",
  },
];

export function ModeTabs({ mode, onChange }: ModeTabsProps) {
  return (
    <div className="mode-tabs" role="tablist" aria-label="Conversion mode">
      {modes.map((item) => {
        const active = item.id === mode;
        return (
          <button
            aria-selected={active}
            className={`mode-tab${active ? " is-active" : ""}`}
            key={item.id}
            onClick={() => onChange(item.id)}
            role="tab"
            type="button"
          >
            <span className="mode-tab-icon">
              <Icon name={item.icon} size={19} />
            </span>
            <span className="mode-tab-copy">
              <span className="mode-tab-label">{item.label}</span>
              <span className="mode-tab-hint">{item.hint}</span>
            </span>
            {active ? <span className="mode-tab-dot" /> : null}
          </button>
        );
      })}
    </div>
  );
}
