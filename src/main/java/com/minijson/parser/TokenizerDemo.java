package com.minijson.parser;

import com.minijson.exception.JsonParseException;
import java.io.IOException;
import java.io.StringReader;

public class TokenizerDemo {
    public static void main(String[] args) throws IOException, JsonParseException {
        String sample = "{\"a\": 1, \"b\": [true, null, \"x\\n\"], \"c\": -2.5e3}";
        JsonTokenizer tokenizer = new JsonTokenizer(new StringReader(sample));

        System.out.println("=== Valid Tokens ===");
        Token token;
        do {
            token = tokenizer.nextToken();
            System.out.println(token);
        } while (token.getType() != TokenType.EOF);

        System.out.println("\n=== Error Cases ===");
        String[] badInputs = {"@", "\"unterminated", "\"bad\\q\"", "\"bad\\u12G4\"", "01", "1.", "1e", "truex", "1abc"};
        for (String bad : badInputs) {
            try {
                JsonTokenizer badTok = new JsonTokenizer(new StringReader(bad));
                while (badTok.nextToken().getType() != TokenType.EOF) {
                    // keep reading until error
                }
                System.out.println("FAIL (no error): " + bad);
            } catch (JsonParseException e) {
                System.out.println(bad + " -> " + e.getMessage());
            }
        }
    }
}