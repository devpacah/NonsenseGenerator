package com.NonSenseGenerator.language;

import com.NonSenseGenerator.model.Gender;
import com.NonSenseGenerator.model.Language;
import com.NonSenseGenerator.model.Token;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Component
public class EnglishRules implements LanguageRules {

    private static final Map<String, String> IRREGULAR_PLURALS = Map.ofEntries(
            Map.entry("man", "men"), Map.entry("woman", "women"), Map.entry("child", "children"),
            Map.entry("person", "people"), Map.entry("mouse", "mice"), Map.entry("foot", "feet"),
            Map.entry("tooth", "teeth"), Map.entry("goose", "geese"), Map.entry("ox", "oxen"),
            Map.entry("wolf", "wolves"), Map.entry("leaf", "leaves"), Map.entry("knife", "knives"),
            Map.entry("life", "lives"), Map.entry("wife", "wives"), Map.entry("half", "halves"),
            Map.entry("loaf", "loaves"), Map.entry("shelf", "shelves"), Map.entry("thief", "thieves"),
            Map.entry("elf", "elves"), Map.entry("calf", "calves"), Map.entry("dwarf", "dwarves"),
            Map.entry("potato", "potatoes"), Map.entry("tomato", "tomatoes"), Map.entry("hero", "heroes"),
            Map.entry("echo", "echoes"), Map.entry("phenomenon", "phenomena"), Map.entry("nucleus", "nuclei"),
            Map.entry("sheep", "sheep"), Map.entry("fish", "fish"), Map.entry("deer", "deer"),
            Map.entry("fauna", "fauna"), Map.entry("flora", "flora"));
    private static final Map<String, String> SINGULARS = IRREGULAR_PLURALS.entrySet().stream()
            .collect(Collectors.toMap(Map.Entry::getValue, Map.Entry::getKey));
    private static final Map<String, Verb> IRREGULAR_VERBS = Map.of(
            "be", new Verb("be", "is", "are"),
            "have", new Verb("have", "has", "have"),
            "do", new Verb("do", "does", "do"),
            "go", new Verb("go", "goes", "go"),
            "undo", new Verb("undo", "undoes", "undo"));
    /** Past forms that the language model does not recognize reliably. */
    private static final Map<String, String> PAST_FORMS = Map.ofEntries(
            Map.entry("drank", "drink"), Map.entry("drunk", "drink"), Map.entry("sang", "sing"), Map.entry("sung", "sing"),
            Map.entry("swam", "swim"), Map.entry("swum", "swim"), Map.entry("rang", "ring"), Map.entry("rung", "ring"),
            Map.entry("sank", "sink"), Map.entry("stole", "steal"), Map.entry("stolen", "steal"), Map.entry("froze", "freeze"),
            Map.entry("frozen", "freeze"), Map.entry("woke", "wake"), Map.entry("woken", "wake"), Map.entry("bit", "bite"),
            Map.entry("bitten", "bite"), Map.entry("hid", "hide"), Map.entry("hidden", "hide"), Map.entry("rode", "ride"),
            Map.entry("ridden", "ride"), Map.entry("shook", "shake"), Map.entry("shaken", "shake"), Map.entry("threw", "throw"),
            Map.entry("thrown", "throw"), Map.entry("tore", "tear"), Map.entry("torn", "tear"), Map.entry("wore", "wear"),
            Map.entry("worn", "wear"), Map.entry("swore", "swear"), Map.entry("stung", "sting"), Map.entry("swung", "swing"),
            Map.entry("dug", "dig"), Map.entry("fed", "feed"), Map.entry("fled", "flee"), Map.entry("slid", "slide"),
            Map.entry("spun", "spin"), Map.entry("stuck", "stick"), Map.entry("swept", "sweep"), Map.entry("wept", "weep"),
            Map.entry("crept", "creep"), Map.entry("knelt", "kneel"), Map.entry("blew", "blow"), Map.entry("blown", "blow"),
            Map.entry("drew", "draw"), Map.entry("drawn", "draw"), Map.entry("flew", "fly"), Map.entry("flown", "fly"));
    private static final Set<String> ENDS_IN_S = Set.of("news", "lens", "series", "species", "scissors", "trousers",
            "pants", "jeans", "clothes", "glasses", "thanks", "chaos", "cosmos", "canvas", "atlas", "christmas", "mathematics",
            "physics", "politics", "economics", "headquarters", "sunglasses", "pyjamas", "pajamas");
    private static final Set<String> FUNCTION_WORDS = Set.of(
            "can", "could", "will", "would", "shall", "should", "may", "might", "must", "ca", "wo", "sha",
            "not", "n't", "why", "when", "where", "how", "there");
    private static final Set<String> PREPOSITIONS = Set.of(
            "about", "above", "across", "after", "against", "along", "alongside", "among", "around", "at",
            "before", "behind", "below", "beneath", "beside", "between", "beyond", "by", "concerning", "despite",
            "down", "during", "for", "from", "in", "inside", "into", "like", "near", "off", "on", "onto", "over",
            "past", "regarding", "through", "throughout", "to", "toward", "towards", "under", "until", "up",
            "upon", "with", "within", "without");
    private static final Pattern HISSING_END = Pattern.compile(".*(s|x|z|ch|sh)");
    private static final Pattern CONSONANT_Y_END = Pattern.compile(".*[^aeiou]y");
    private static final Pattern VOWEL_SOUND =
            Pattern.compile("(?!(uni([^nm]|$)|us[aeiu]|eu|ut[ei]|ura|one\\b|once\\b|ubiq))[aeiou].*|(hour|honest|honou?r|heir).*");

    @Override
    public Language language() {
        return Language.ENGLISH;
    }

    @Override
    public Noun noun(String singular, Gender gender) {
        String base = SINGULARS.getOrDefault(singular, singular);
        String irregular = IRREGULAR_PLURALS.get(base);
        return new Noun(base, irregular != null ? irregular : withS(base), null);
    }

    @Override
    public Adjective adjective(String base) {
        return Adjective.invariable(base);
    }

    /** The singular of a noun that the language model may have returned unchanged. */
    public String singular(String lemma) {
        if (SINGULARS.containsKey(lemma)) {
            return SINGULARS.get(lemma);
        }
        boolean plural = lemma.matches(".{3,}[^su]s") && !lemma.endsWith("is") && !ENDS_IN_S.contains(lemma);
        return plural ? lemma.substring(0, lemma.length() - 1) : lemma;
    }

    /** The infinitive of a verb that the language model may have returned unchanged. */
    public String infinitive(String lemma) {
        return PAST_FORMS.getOrDefault(lemma, lemma);
    }

    @Override
    public Verb verb(String infinitive) {
        Verb irregular = IRREGULAR_VERBS.get(infinitive);
        return irregular != null ? irregular : new Verb(infinitive, withS(infinitive), infinitive);
    }

    @Override
    public String nounPhrase(Determiner determiner, Noun noun, boolean plural, List<Adjective> adjectives) {
        List<String> words = new ArrayList<>();
        adjectives.forEach(adjective -> words.add(adjective.masculine()));
        words.add(noun.form(plural));
        if (noun.name()) {
            return String.join(" ", words);
        }
        String first = switch (determiner) {
            case THE -> "the";
            case A -> takesAn(words.getFirst()) ? "an" : "a";
            case THIS -> plural ? "these" : "this";
            case THAT -> plural ? "those" : "that";
            case EVERY -> "every";
        };
        return first + " " + String.join(" ", words);
    }

    @Override
    public String fitArticle(String article, String nextWord, Gender gender) {
        return switch (article) {
            case "a", "an" -> takesAn(nextWord) ? "an" : "a";
            case "A", "An" -> takesAn(nextWord) ? "An" : "A";
            default -> article;
        };
    }

    @Override
    public boolean isUsablePreposition(String word) {
        return PREPOSITIONS.contains(word);
    }

    @Override
    public boolean isFunctionWord(Token token) {
        return FUNCTION_WORDS.contains(token.text().toLowerCase(Locale.ROOT)) || FUNCTION_WORDS.contains(token.lemma());
    }

    @Override
    public List<String> describe(Token token) {
        String word = token.text().toLowerCase(Locale.ROOT);
        return switch (token.tag()) {
            case "NOUN" -> List.of("word.noun",
                    word.equals(noun(token.lemma(), null).singular()) ? "form.singular" : "form.plural");
            case "VERB" -> List.of("word.verb", verbForm(word, token.lemma()));
            case "ADJ" -> word.equals(token.lemma()) ? List.of("word.adjective")
                    : word.endsWith("est") ? List.of("word.adjective", "form.superlative")
                    : word.endsWith("er") ? List.of("word.adjective", "form.comparative")
                    : List.of("word.adjective");
            default -> List.of("word.adverb");
        };
    }

    private String verbForm(String word, String lemma) {
        if (word.equals(lemma)) {
            return "form.infinitive";
        }
        if (word.equals(verb(lemma).singular())) {
            return "form.third-singular";
        }
        return word.endsWith("ing") ? "form.gerund" : "form.past";
    }

    @Override
    public String and() {
        return "and";
    }

    @Override
    public String that() {
        return "that";
    }

    private static boolean takesAn(String nextWord) {
        return VOWEL_SOUND.matcher(nextWord.toLowerCase(Locale.ROOT)).matches();
    }

    private static String withS(String word) {
        if (HISSING_END.matcher(word).matches()) {
            return word + "es";
        }
        if (CONSONANT_Y_END.matcher(word).matches()) {
            return word.substring(0, word.length() - 1) + "ies";
        }
        return word + "s";
    }
}
