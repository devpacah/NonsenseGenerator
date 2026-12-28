package com.NonSenseGenerator.model;

import java.util.List;
import java.util.stream.Collectors;

/**
 * A generated sentence, kept as plain pieces of text instead of HTML so the page can escape
 * every piece and decide for itself how to highlight the words that were filled in.
 */
public record GeneratedSentence(List<Segment> segments) {

    public record Segment(String text, boolean highlighted) {
    }

    public GeneratedSentence {
        segments = List.copyOf(segments);
    }

    public static GeneratedSentence plain(String text) {
        return new GeneratedSentence(List.of(new Segment(text, false)));
    }

    public String text() {
        return segments.stream().map(Segment::text).collect(Collectors.joining());
    }
}
