package com.NonSenseGenerator.model;

/**
 * One word or punctuation mark of the analyzed text.
 *
 * @param lemma  base form of the word, for example "mouse" for "mice"
 * @param tag    part of speech, using Google's names
 * @param head   index of the token this one depends on; a root points to itself
 * @param proper whether this is a name
 * @param gender grammatical gender, or null if unknown or if the language has none
 * @param start  position of the first character in the text, or -1 if unknown
 */
public record Token(String text, String lemma, String tag, int head, String label,
                    boolean proper, Gender gender, int start) {

    public Token(String text, String lemma, String tag, int head, String label) {
        this(text, lemma, tag, head, label, false, null, -1);
    }
}
