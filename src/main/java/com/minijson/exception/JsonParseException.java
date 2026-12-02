package com.minijson.exception;

/** Checked syntax error with source line, column and character index. */
public class JsonParseException extends JsonException {
    private static final long serialVersionUID = 1L;

    private final int line, column, index;

    public JsonParseException(String msg, int line, int column, int index) {
        super(msg);
        this.line = line;
        this.column = column;
        this.index = index;
    }

    public JsonParseException(String msg, Throwable cause) {
        super(msg, cause);
        this.line = this.column = this.index = -1;
    }

    public int getLine() {
        return line;
    }

    public int getColumn() {
        return column;
    }

    public int getIndex() {
        return index;
    }

    @Override
    public String getMessage() {
        if(line > 0) {
            return super.getMessage() + " (line " + line + ", column " + column + ", index " + index + ")";
        }
        return super.getMessage();
    }
}
