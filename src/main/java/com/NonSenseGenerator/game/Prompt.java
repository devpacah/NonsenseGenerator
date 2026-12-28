package com.NonSenseGenerator.game;

import java.util.List;

/**
 * One question for the player.
 *
 * @param token       index of the word in the analyzed text
 * @param description message codes: the kind of word, then its form
 */
public record Prompt(int token, List<String> description) {
}
