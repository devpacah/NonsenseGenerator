package com.NonSenseGenerator.generation;

import com.NonSenseGenerator.language.Adjective;
import com.NonSenseGenerator.language.LanguageRules;
import com.NonSenseGenerator.language.Noun;
import com.NonSenseGenerator.model.Gender;
import com.NonSenseGenerator.model.Language;
import com.NonSenseGenerator.model.Theme;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;

/**
 * Loads the files in the dataset folder once at startup. Lines hold a word in its base form. Extra
 * columns, separated by "|", are for what the rules cannot know:
 * nouns {@code word|gender (m or f)|plural}, adjectives {@code word|masculine plural}, people {@code subject|object}.
 */
@Component
public class Dataset {

    private final Map<Language, Map<Theme, Vocabulary>> vocabularies = new EnumMap<>(Language.class);
    private final Map<Language, Map<Theme, List<Template>>> templates = new EnumMap<>(Language.class);
    private final Map<Language, List<String>> stories = new EnumMap<>(Language.class);
    private final Map<Language, LanguageRules> rules = new EnumMap<>(Language.class);

    public Dataset(List<LanguageRules> allRules) {
        for (LanguageRules languageRules : allRules) {
            Language language = languageRules.language();
            rules.put(language, languageRules);
            vocabularies.put(language, new EnumMap<>(Theme.class));
            templates.put(language, new EnumMap<>(Theme.class));
            for (Theme theme : Theme.values()) {
                String folder = language.code() + "/" + theme.name().toLowerCase(Locale.ROOT) + "/";
                vocabularies.get(language).put(theme, load(languageRules, language.code() + "/common/", folder));
                templates.get(language).put(theme, loadTemplates(folder, language));
            }
            stories.put(language, lines(language.code() + "/stories", Function.identity()));
        }
    }

    public Vocabulary vocabulary(Language language, Theme theme) {
        return vocabularies.get(language).get(theme);
    }

    public List<Template> templates(Language language, Theme theme) {
        return templates.get(language).get(theme);
    }

    public LanguageRules rules(Language language) {
        return rules.get(language);
    }

    public String randomStory(Language language) {
        return Vocabulary.pick(stories.get(language));
    }

    private static List<Template> loadTemplates(String folder, Language language) {
        List<String> sentences = lines(folder + "templates", Function.identity());
        List<Template> templates = new ArrayList<>();
        for (int i = 0; i < sentences.size(); i++) {
            templates.add(Template.of(i + 1, sentences.get(i), language));
        }
        return List.copyOf(templates);
    }

    private static Vocabulary load(LanguageRules rules, String common, String theme) {
        return new Vocabulary(rules,
                lines(theme + "nouns", line -> parseNoun(rules, line.split("\\|"))),
                lines(theme + "adjectives", line -> parseAdjective(rules, line.split("\\|"))),
                lines(theme + "verbs", rules::verb),
                lines(theme + "places", Function.identity()),
                lines(common + "adverbs", Function.identity()),
                lines(common + "adpositions", Function.identity()),
                lines(common + "conjunctions", Function.identity()),
                lines(common + "people", line -> new Vocabulary.People(line.split("\\|")[0], line.split("\\|")[1])));
    }

    private static Noun parseNoun(LanguageRules rules, String[] columns) {
        Gender gender = columns.length < 2 ? null : columns[1].equals("f") ? Gender.FEMININE : Gender.MASCULINE;
        Noun noun = rules.noun(columns[0], gender);
        return columns.length < 3 ? noun : new Noun(noun.singular(), columns[2], noun.gender());
    }

    private static Adjective parseAdjective(LanguageRules rules, String[] columns) {
        Adjective adjective = rules.adjective(columns[0]);
        return columns.length < 2 ? adjective : new Adjective(adjective.masculine(), adjective.feminine(),
                columns[1], adjective.femininePlural());
    }

    private static <T> List<T> lines(String file, Function<String, T> parser) {
        String path = "dataset/" + file + ".txt";
        try {
            List<T> lines = new ClassPathResource(path).getContentAsString(StandardCharsets.UTF_8).lines()
                    .map(String::strip).filter(line -> !line.isEmpty()).map(parser).toList();
            if (lines.isEmpty()) {
                throw new IllegalStateException("Dataset is empty: " + path);
            }
            return lines;
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read " + path, e);
        }
    }
}
