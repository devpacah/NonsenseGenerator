package com.NonSenseGenerator.model;

/** Who analyzed the sentence, and why. */
public enum AnalysisSource {
    GOOGLE,
    /** The built-in tagger, because there is no Google API key. */
    LOCAL,
    /** The built-in tagger, because Google could not be used. */
    LOCAL_AFTER_FAILURE
}
