package com.minijson.parser;

enum TokenType {
    BEGIN_OBJECT, END_OBJECT, BEGIN_ARRAY, END_ARRAY, STRING, NUMBER, TRUE, FALSE, NULL, COMMA, COLON, EOF
}
