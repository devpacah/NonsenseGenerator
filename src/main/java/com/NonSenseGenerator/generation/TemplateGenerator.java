package com.NonSenseGenerator.generation;

import com.NonSenseGenerator.model.GeneratedSentence;
import com.NonSenseGenerator.model.GeneratedSentence.Segment;
import com.NonSenseGenerator.model.PartOfSpeech;
import com.NonSenseGenerator.model.Template;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Fills the placeholders of a predefined template. */
@Component
public class TemplateGenerator {

    private static final Pattern PLACEHOLDER = Pattern.compile("\\$\\{([A-Z]+)}");

    public GeneratedSentence generate(Template template, WordBag words) {
        String content = template.getContent();
        List<Segment> segments = new ArrayList<>();
        Matcher matcher = PLACEHOLDER.matcher(content);
        int position = 0;

        while (matcher.find()) {
            String before = content.substring(position, matcher.start());
            String word = wordFor(matcher.group(1), words);
            if (before.endsWith(" a ") && English.takesAn(word)) {
                before = before.stripTrailing() + "n ";
            }
            if (!before.isEmpty()) {
                segments.add(new Segment(before, false));
            }
            segments.add(new Segment(word, true));
            position = matcher.end();
        }
        segments.add(new Segment(content.substring(position), false));
        return new GeneratedSentence(segments);
    }

    private static String wordFor(String placeholder, WordBag words) {
        return switch (placeholder) {
            case "NOUNS" -> words.next(PartOfSpeech.NOUN, English::plural);
            case "VERBS" -> words.next(PartOfSpeech.VERB, English::thirdPerson);
            default -> words.next(PartOfSpeech.valueOf(placeholder));
        };
    }
}
