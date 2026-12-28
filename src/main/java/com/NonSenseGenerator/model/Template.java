package com.NonSenseGenerator.model;



// This enum holds all pre-defined templates for generating nonsense text
public enum Template {
    // Each template has placeholders like ${NOUN} that get replaced with real words
    TEMPLATE_1("Captain ${NOUN} ordered the ${ADJ} vessel to ${VERB} ${ADV} ${ADP} the drifting ${NOUN} beyond ${PLACE}, its engines roaring ${ADV}."),
    TEMPLATE_2("When the three ${ADJ} ${NOUN} ${VERB} ${ADV} over the ruins of ${PLACE}, the sky blooms with ribbons of ${NOUN} ${ADP} the fractured stars."),
    TEMPLATE_3("Two ${ADJ} ${NOUN} ${VERB} ${ADV} ${ADP} the quantum divide near ${PLACE}, fracturing shards of the ${NOUN} into ${ADJ} dust."),
    TEMPLATE_4("The ruins of ${PLACE}, guarded by ${ADJ} ${NOUN}, ${VERB} ${ADV} ${ADP} the horizon, their shadows stretching ${ADV}."),
    TEMPLATE_5("Pilgrims gather at the ${ADJ} gates of ${PLACE}, where ${NOUN} ${VERB} ${ADV} ${ADP} the violet sky, casting ${ADJ} reflections."),
    TEMPLATE_6("A legion of ${ADJ} ${NOUN} ${VERB} ${ADV} ${ADP} the sands of ${PLACE}, dragging ${NOUN} ${ADP} their wake."),
    TEMPLATE_7("In the heart of ${PLACE}, the ${ADJ} ${NOUN} ${VERB} ${ADV} ${ADP} the molten core, shaping ${NOUN} from stardust."),
    TEMPLATE_8("At the edge of ${PLACE}, a ${ADJ} ${NOUN} ${VERB} ${ADV} ${ADP} the void, drawing ${NOUN} into its spiral."),
    TEMPLATE_9("Only in ${PLACE} can a ${ADJ} ${NOUN} ${VERB} ${ADV} ${ADP} the crucible, unleashing ${NOUN} upon reality."),
    TEMPLATE_10("The ${ADJ} incantation at ${PLACE} causes ${NOUN} to ${VERB} ${ADV} ${ADP} the stars, rewriting time itself.");

    private final String content;

    // Constructor for the enum values
    Template(String content) {
        this.content = content;
    }

    public String getContent(){
        return content;
    }
    // This method finds a template by name
    // It throws an exception if the template doesn't exist
    public static Template fromName(String name) {
        try {
            return Template.valueOf(name.toUpperCase());
        } catch (IllegalArgumentException e) {
            // This happens if someone tries to use a template that doesn't exist
            throw new IllegalArgumentException("No enum constant found for: " +name);
        }
    }
}