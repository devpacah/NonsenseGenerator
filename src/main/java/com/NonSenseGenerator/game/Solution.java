package com.NonSenseGenerator.game;

import com.NonSenseGenerator.model.GeneratedSentence;
import com.NonSenseGenerator.model.TreeNode;

/** The text with the player's words, the original with the replaced words marked, and its syntax tree. */
public record Solution(GeneratedSentence filled, GeneratedSentence original, TreeNode syntaxTree) {
}
