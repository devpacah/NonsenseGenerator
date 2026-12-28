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
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.NonSenseGenerator.model.Gender.FEMININE;
import static com.NonSenseGenerator.model.Gender.MASCULINE;

/** Italian: regular endings by rule, the most common exceptions from lists. */
@Component
public class ItalianRules implements LanguageRules {

    private static final Map<String, String> IRREGULAR_PLURALS = Map.ofEntries(
            Map.entry("uomo", "uomini"), Map.entry("dio", "dei"), Map.entry("bue", "buoi"), Map.entry("ala", "ali"),
            Map.entry("arma", "armi"), Map.entry("mano", "mani"), Map.entry("uovo", "uova"), Map.entry("dito", "dita"),
            Map.entry("braccio", "braccia"), Map.entry("ginocchio", "ginocchia"), Map.entry("labbro", "labbra"),
            Map.entry("osso", "ossa"), Map.entry("paio", "paia"), Map.entry("moglie", "mogli"), Map.entry("zio", "zii"),
            Map.entry("tempio", "templi"), Map.entry("greco", "greci"), Map.entry("porco", "porci"),
            Map.entry("foto", "foto"), Map.entry("moto", "moto"), Map.entry("auto", "auto"), Map.entry("radio", "radio"),
            Map.entry("cinema", "cinema"), Map.entry("re", "re"));
    private static final Map<String, String[]> IRREGULAR_VERBS = Map.ofEntries(
            present("essere", "è", "sono"), present("avere", "ha", "hanno"), present("andare", "va", "vanno"),
            present("fare", "fa", "fanno"), present("stare", "sta", "stanno"), present("dare", "dà", "danno"),
            present("bere", "beve", "bevono"), present("potere", "può", "possono"), present("volere", "vuole", "vogliono"),
            present("dovere", "deve", "devono"), present("sapere", "sa", "sanno"), present("uscire", "esce", "escono"),
            present("riuscire", "riesce", "riescono"), present("morire", "muore", "muoiono"),
            present("dire", "dice", "dicono"), present("maledire", "maledice", "maledicono"),
            present("benedire", "benedice", "benedicono"), present("salire", "sale", "salgono"),
            present("udire", "ode", "odono"), present("rimanere", "rimane", "rimangono"),
            present("sedere", "siede", "siedono"), present("piacere", "piace", "piacciono"),
            present("scegliere", "sceglie", "scelgono"), present("togliere", "toglie", "tolgono"),
            present("cogliere", "coglie", "colgono"), present("raccogliere", "raccoglie", "raccolgono"),
            present("sciogliere", "scioglie", "sciolgono"), present("spegnere", "spegne", "spengono"),
            present("cuocere", "cuoce", "cuociono"), present("muovere", "muove", "muovono"),
            present("cucire", "cuce", "cuciono"));
    /** Irregular endings that also apply to verbs made from these, such as "comporre" or "prevenire". */
    private static final Map<String, String[]> IRREGULAR_ENDINGS = Map.ofEntries(
            present("porre", "pone", "pongono"), present("trarre", "trae", "traggono"),
            present("durre", "duce", "ducono"), present("venire", "viene", "vengono"),
            present("tenere", "tiene", "tengono"));
    private static final Pattern IRE_WITHOUT_ISC = Pattern.compile(
            ".*(aprire|coprire|offrire|soffrire|dormire|sentire|partire|servire|seguire|vestire|fuggire|bollire|vertire)");
    private static final Set<String> FUNCTION_WORDS = Set.of(
            "potere", "dovere", "volere", "non", "perché", "quando", "dove", "come", "ci", "vi", "più", "molto", "così");
    // These never merge with the article that follows, unlike "di" + "il" = "del"
    private static final Set<String> PREPOSITIONS = Set.of(
            "sotto", "sopra", "dietro", "verso", "contro", "oltre", "attraverso", "lungo", "dentro", "durante",
            "presso", "senza", "tra", "fra", "per", "dopo", "mediante", "secondo");

    private static final String VOWELS = "aeiouàèéìòóù";
    private static final Pattern STARTS_WITH_VOWEL = Pattern.compile("(?!i[" + VOWELS + "])[h" + VOWELS + "].*");
    private static final Pattern NEEDS_LO = Pattern.compile("(s[^h" + VOWELS + "]|z|gn|ps|pn|x|y|i[" + VOWELS + "]).*");
    /** il, lo, la..., the forms merged with a preposition such as "nello", and "quello". */
    private static final Pattern DEFINITE = Pattern.compile("(de|ne|su|da|a|que)(l|llo|lla|ll'|i|gli|lle)|(il|lo|la|l'|i|gli|le)");

    private static Map.Entry<String, String[]> present(String infinitive, String singular, String plural) {
        return Map.entry(infinitive, new String[]{singular, plural});
    }

    @Override
    public Language language() {
        return Language.ITALIAN;
    }

    @Override
    public Noun noun(String singular, Gender gender) {
        Gender known = gender != null ? gender : guessGender(singular);
        String irregular = IRREGULAR_PLURALS.get(singular);
        return new Noun(singular, irregular != null ? irregular : plural(singular, known), known);
    }

    public static Gender guessGender(String singular) {
        boolean feminine = singular.matches(".*(zione|sione|gione|tà|tù|trice|ie|ice|udine)|mano|moglie|nave|notte|luce|voce")
                || singular.endsWith("a") && !singular.matches(".*(ista|ogramma|cida|nauta)|problema|sistema|programma|tema"
                        + "|poema|fantasma|dramma|clima|schema|dilemma|enigma|panorama|pianeta|poeta|atleta|profeta|papa|cinema");
        return feminine ? FEMININE : MASCULINE;
    }

    private static String plural(String word, Gender gender) {
        String stem = word.isEmpty() ? word : word.substring(0, word.length() - 1);
        if (word.endsWith("a")) {
            boolean hard = stem.endsWith("c") || stem.endsWith("g");
            if (gender == MASCULINE) {
                return stem + (hard ? "hi" : "i");
            }
            if (hard) {
                return stem + "he";
            }
            // "ciliegia" keeps the i, "arancia" does not
            return stem.matches(".*[^" + VOWELS + "][cg]i") ? stem.substring(0, stem.length() - 1) + "e" : stem + "e";
        }
        if (word.endsWith("io")) {
            return stem;
        }
        if (word.matches(".*(ologo|ico)") && !word.matches("antico|carico|fico|valico|dialogo|catalogo")) {
            return stem + "i";
        }
        if (word.endsWith("co") || word.endsWith("go")) {
            return stem + "hi";
        }
        if (word.endsWith("o") || word.endsWith("e") && !word.endsWith("ie")) {
            return stem + "i";
        }
        return word; // città, bar, crisi, serie
    }

    @Override
    public Adjective adjective(String base) {
        if (base.endsWith("o")) {
            String feminine = base.substring(0, base.length() - 1) + "a";
            return new Adjective(base, feminine, plural(base, MASCULINE), plural(feminine, FEMININE));
        }
        if (base.endsWith("tore")) {
            String stem = base.substring(0, base.length() - 3);
            return new Adjective(base, stem + "rice", stem + "ori", stem + "rici");
        }
        if (base.endsWith("e")) {
            String plural = plural(base, MASCULINE);
            return new Adjective(base, base, plural, plural);
        }
        if (base.endsWith("ista")) {
            return new Adjective(base, base, plural(base, MASCULINE), plural(base, FEMININE));
        }
        return Adjective.invariable(base); // blu, rosa, viola
    }

    @Override
    public Verb verb(String infinitive) {
        String base = infinitive.endsWith("rsi") ? infinitive.substring(0, infinitive.length() - 2) + "e" : infinitive;
        String[] irregular = IRREGULAR_VERBS.get(base);
        if (irregular != null) {
            return new Verb(base, irregular[0], irregular[1]);
        }
        for (var entry : IRREGULAR_ENDINGS.entrySet()) {
            if (base.endsWith(entry.getKey())) {
                String prefix = base.substring(0, base.length() - entry.getKey().length());
                return new Verb(base, prefix + entry.getValue()[0], prefix + entry.getValue()[1]);
            }
        }
        if (base.length() < 5 || !base.matches(".*[aei]re")) {
            return new Verb(infinitive, infinitive, infinitive);
        }
        String stem = base.substring(0, base.length() - 3);
        if (base.endsWith("are")) {
            return new Verb(base, stem + "a", stem + "ano");
        }
        if (base.endsWith("ire") && !IRE_WITHOUT_ISC.matcher(base).matches()) {
            return new Verb(base, stem + "isce", stem + "iscono");
        }
        return new Verb(base, stem + "e", stem + "ono");
    }

    @Override
    public String nounPhrase(Determiner determiner, Noun noun, boolean plural, List<Adjective> adjectives) {
        String word = noun.form(plural);
        String first = switch (determiner) {
            case THE -> definite("", word, noun.gender(), plural);
            case A -> indefinite(word, noun.gender());
            case THIS -> plural ? (noun.gender() == FEMININE ? "queste" : "questi")
                    : isVowel(word) ? "quest'" : noun.gender() == FEMININE ? "questa" : "questo";
            case THAT -> definite("que", word, noun.gender(), plural);
            case EVERY -> "ogni";
        };
        String phrase = noun.name() ? word : Texts.join(first, word);
        // adjectives follow the noun: "il drago antico e feroce"
        return adjectives.isEmpty() ? phrase : phrase + " " + adjectives.stream()
                .map(adjective -> adjective.form(noun.gender(), plural)).collect(Collectors.joining(" e "));
    }

    /** @param prefix a merged preposition such as "ne" in "nello", "que" for "quello", or empty */
    private static String definite(String prefix, String nextWord, Gender gender, boolean plural) {
        String next = nextWord.toLowerCase(Locale.ROOT);
        boolean loForm = NEEDS_LO.matcher(next).matches();
        String article;
        if (gender == FEMININE) {
            article = plural ? "le" : isVowel(next) ? "l'" : "la";
        } else if (plural) {
            article = loForm || isVowel(next) ? "gli" : "i";
        } else {
            article = isVowel(next) ? "l'" : loForm ? "lo" : "il";
        }
        if (prefix.isEmpty()) {
            return article;
        }
        return switch (article) {
            case "il" -> prefix + "l";
            case "i", "gli" -> prefix + article;
            default -> prefix + "l" + article;
        };
    }

    private static String indefinite(String nextWord, Gender gender) {
        String next = nextWord.toLowerCase(Locale.ROOT);
        if (gender == FEMININE) {
            return isVowel(next) ? "un'" : "una";
        }
        return NEEDS_LO.matcher(next).matches() ? "uno" : "un";
    }

    private static boolean isVowel(String word) {
        return STARTS_WITH_VOWEL.matcher(word.toLowerCase(Locale.ROOT)).matches();
    }

    @Override
    public String fitArticle(String article, String nextWord, Gender gender) {
        String lower = article.toLowerCase(Locale.ROOT).replace('’', '\'');
        String fitted;
        Matcher definite = DEFINITE.matcher(lower);
        if (lower.matches("un|uno|una|un'")) {
            fitted = indefinite(nextWord, lower.equals("una") || lower.equals("un'") ? FEMININE : MASCULINE);
        } else if (definite.matches()) {
            String prefix = definite.group(1) == null ? "" : definite.group(1);
            String ending = lower.substring(prefix.length());
            Gender articleGender = ending.matches("lla|la|lle|le") ? FEMININE
                    : ending.endsWith("'") && gender != null ? gender : MASCULINE;
            fitted = definite(prefix, nextWord, articleGender, ending.matches("i|gli|le|lle"));
        } else {
            return article;
        }
        return Character.isUpperCase(article.charAt(0)) ? Texts.capitalize(fitted) : fitted;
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
            case "NOUN" -> {
                Noun noun = noun(token.lemma(), token.gender());
                yield List.of("word.noun", genderCode(noun.gender()),
                        word.equals(noun.singular()) ? "form.singular" : "form.plural");
            }
            case "ADJ" -> describeAdjective(word, token.lemma());
            case "VERB" -> describeVerb(word, token.lemma());
            default -> List.of("word.adverb");
        };
    }

    private List<String> describeAdjective(String word, String lemma) {
        Adjective adjective = adjective(lemma);
        List<String> codes = new ArrayList<>(List.of("word.adjective"));
        boolean plural = !word.equals(adjective.masculine()) && !word.equals(adjective.feminine());
        if (!adjective.masculine().equals(adjective.feminine())) {
            codes.add(genderCode(word.equals(adjective.feminine()) || word.equals(adjective.femininePlural())
                    ? FEMININE : MASCULINE));
        }
        codes.add(plural ? "form.plural" : "form.singular");
        return codes;
    }

    private List<String> describeVerb(String word, String lemma) {
        Verb verb = verb(lemma);
        if (word.matches(".*(are|ere|ire|rre)")) {
            return List.of("word.verb", "form.infinitive");
        }
        if (word.equals(verb.singular())) {
            return List.of("word.verb", "form.third-singular");
        }
        if (word.equals(verb.plural())) {
            return List.of("word.verb", "form.third-plural");
        }
        if (word.endsWith("ndo")) {
            return List.of("word.verb", "form.gerund");
        }
        if (word.matches(".*[aiu]t[oaie]")) {
            return List.of("word.verb", "form.participle",
                    genderCode(word.endsWith("a") || word.endsWith("e") ? FEMININE : MASCULINE),
                    word.endsWith("i") || word.endsWith("e") ? "form.plural" : "form.singular");
        }
        return List.of("word.verb", "form.past");
    }

    private static String genderCode(Gender gender) {
        return gender == FEMININE ? "form.feminine" : "form.masculine";
    }

    @Override
    public String and() {
        return "e";
    }

    @Override
    public String that() {
        return "che";
    }
}
