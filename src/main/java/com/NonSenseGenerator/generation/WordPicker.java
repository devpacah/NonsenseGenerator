package com.NonSenseGenerator.generation;

import com.NonSenseGenerator.model.PartOfSpeech;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/** Picks random words from the dataset files, which are loaded once at startup. */
@Component
public class WordPicker {

    private final Map<PartOfSpeech, List<String>> words = new EnumMap<>(PartOfSpeech.class);

    public WordPicker() throws IOException {
        for (PartOfSpeech pos : PartOfSpeech.values()) {
            String path = "dataset/" + pos.dataset() + ".txt";
            List<String> entries = new ClassPathResource(path).getContentAsString(StandardCharsets.UTF_8)
                    .lines().map(String::strip).filter(line -> !line.isEmpty()).toList();
            if (entries.isEmpty()) {
                throw new IllegalStateException("Dataset is empty: " + path);
            }
            words.put(pos, entries);
        }
    }

    public String randomWord(PartOfSpeech pos) {
        List<String> entries = words.get(pos);
        return entries.get(ThreadLocalRandom.current().nextInt(entries.size()));
    }
}
