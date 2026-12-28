package com.NonSenseGenerator.model;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * The predefined sentences. ${NOUNS} asks for a plural noun and ${VERBS} for a third person verb;
 * the other placeholders are names of {@link PartOfSpeech}.
 */
public enum Template {
    TEMPLATE_1("Captain ${NOUN} ordered the ${ADJ} vessel to ${VERB} ${ADV} ${ADP} the drifting ${NOUN} beyond ${PLACE}, its engines roaring ${ADV}."),
    TEMPLATE_2("When the three ${ADJ} ${NOUNS} ${VERB} ${ADV} over the ruins of ${PLACE}, the sky blooms with ribbons of ${NOUN} ${ADP} the fractured stars."),
    TEMPLATE_3("Two ${ADJ} ${NOUNS} ${VERB} ${ADV} ${ADP} the quantum divide near ${PLACE}, fracturing shards of the ${NOUN} into ${ADJ} dust."),
    TEMPLATE_4("The ruins of ${PLACE}, guarded by ${ADJ} ${NOUNS}, ${VERB} ${ADV} ${ADP} the horizon, their shadows stretching ${ADV}."),
    TEMPLATE_5("Pilgrims gather at the ${ADJ} gates of ${PLACE}, where ${NOUNS} ${VERB} ${ADV} ${ADP} the violet sky, casting ${ADJ} reflections."),
    TEMPLATE_6("A legion of ${ADJ} ${NOUNS} ${VERB} ${ADV} ${ADP} the sands of ${PLACE}, dragging ${NOUNS} ${ADP} their wake."),
    TEMPLATE_7("In the heart of ${PLACE}, the ${ADJ} ${NOUNS} ${VERB} ${ADV} ${ADP} the molten core, shaping ${NOUNS} from stardust."),
    TEMPLATE_8("At the edge of ${PLACE}, a ${ADJ} ${NOUN} ${VERBS} ${ADV} ${ADP} the void, drawing ${NOUNS} into its spiral."),
    TEMPLATE_9("Only in ${PLACE} can a ${ADJ} ${NOUN} ${VERB} ${ADV} ${ADP} the crucible, unleashing ${NOUNS} upon reality."),
    TEMPLATE_10("The ${ADJ} incantation at ${PLACE} causes ${NOUNS} to ${VERB} ${ADV} ${ADP} the stars, rewriting time itself.");

    private static final Pattern PLACEHOLDER = Pattern.compile("\\$\\{([A-Z]+)}");

    private final String content;

    Template(String content) {
        this.content = content;
    }

    public String getContent() {
        return content;
    }

    /** The template as a person would read it, for example "Captain [noun] ordered the [adj] vessel". */
    public String getPreview() {
        return PLACEHOLDER.matcher(content)
                .replaceAll(match -> "[" + match.group(1).toLowerCase(Locale.ROOT) + "]");
    }
}
