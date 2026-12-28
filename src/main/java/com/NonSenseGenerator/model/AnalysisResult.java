package com.NonSenseGenerator.model;

/**
 * Everything the page shows for one request.
 *
 * @param toxicity percentage from 0 to 100, or null when the check was unavailable
 */
public record AnalysisResult(GeneratedSentence sentence, Double toxicity, TreeNode syntaxTree) {
}
