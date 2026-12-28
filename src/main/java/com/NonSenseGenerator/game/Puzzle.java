package com.NonSenseGenerator.game;

import java.util.List;

/** A text with some words to ask for. */
public record Puzzle(String text, List<Prompt> prompts) {
}
