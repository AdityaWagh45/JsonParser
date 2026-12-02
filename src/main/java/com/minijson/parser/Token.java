package com.minijson.parser;

import java.util.Objects;

final class Token {
    private final TokenType type;
    private final String text;
    private final int line, column, index;

    Token(TokenType type, String text, int line, int column, int index) {
        this.type = Objects.requireNonNull(type, "Token type must not be null");
        this.text = Objects.requireNonNull(text, "String must not be null");
        this.line = line;
        this.column = column;
        this.index = index;
    }

    TokenType getType() {
        return type;
    }

    String getText() {
        return text;
    }

    int getLine() {
        return line;
    }

    int getColumn() {
        return column;
    }

    int getIndex() {
        return index;
    }

    @Override
    public String toString() {
        return text.isEmpty() ?
        type + " @ " + line + ":" + column :
        type + "(" + text + ") @ " + line + ":" + column;
    }
}
