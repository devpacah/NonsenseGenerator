package com.NonSenseGenerator.model;

/** One word or punctuation mark of the analyzed sentence. */
public record Token(String text, String lemma, String tag, int head, String label) {
}
