package com.NonSenseGenerator.model;

/**
 * Everything the page shows for one request.
 *
 * @param toxicity percentage from 0 to 100, or null when it is unknown
 */
public record AnalysisResult(GeneratedSentence sentence, Double toxicity, TreeNode syntaxTree,
                             AnalysisSource source) {
}
