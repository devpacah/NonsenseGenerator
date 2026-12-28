package com.NonSenseGenerator;

import com.NonSenseGenerator.model.Token;

/** Shortcuts for building tokens in tests. */
public final class Tokens {
    private Tokens() {
    }

    public static Token token(String text, String tag) {
        return new Token(text, text, tag, 0, "DEP");
    }

    public static Token token(String text, int head, String label) {
        return new Token(text, text, "NOUN", head, label);
    }
}
