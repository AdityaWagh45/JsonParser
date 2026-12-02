export type ConversionMode = "json-to-java" | "java-to-json";

export type DiagnosticLevel = "error" | "warning" | "info";

export interface Diagnostic {
  level: DiagnosticLevel;
  message: string;
  line?: number;
  column?: number;
}

export interface ConversionStats {
  classes?: number;
  fields?: number;
  lines?: number;
  characters?: number;
}

export interface ConversionResult {
  output: string;
  diagnostics: Diagnostic[];
  stats: ConversionStats;
  classNames?: string[];
}

export type JavaStyle = "pojo" | "record" | "public-fields";
export type NumberType = "BigDecimal" | "double";
export type CollectionType = "list" | "array";
export type IndentSize = 2 | 4;

export interface JsonToJavaOptions {
  className: string;
  packageName: string;
  style: JavaStyle;
  numberType: NumberType;
  collectionType: CollectionType;
  indent: IndentSize;
}

export interface JavaToJsonOptions {
  rootClass: string;
  includeNulls: boolean;
  sampleArrays: boolean;
  useJsonProperty: boolean;
  indent: IndentSize;
}

export const DEFAULT_JSON_TO_JAVA_OPTIONS: JsonToJavaOptions = {
  className: "Root",
  packageName: "com.example.generated",
  style: "pojo",
  numberType: "BigDecimal",
  collectionType: "list",
  indent: 2,
};

export const DEFAULT_JAVA_TO_JSON_OPTIONS: JavaToJsonOptions = {
  rootClass: "",
  includeNulls: true,
  sampleArrays: true,
  useJsonProperty: true,
  indent: 2,
};
