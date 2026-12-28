package com.NonSenseGenerator.controller;

import com.NonSenseGenerator.game.Puzzle;
import com.NonSenseGenerator.game.Solution;
import com.NonSenseGenerator.game.WordGame;
import com.NonSenseGenerator.model.Language;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.Locale;

/** The word game: choose a text, answer the questions, read the result. */
@Controller
@RequestMapping("/game")
public class GameController {

    private static final String VIEW = "game";
    private static final int DEFAULT_BLANKS = 8;

    private final WordGame game;
    private final ErrorMessages errors;
    private final JsonMapper jsonMapper;

    GameController(WordGame game, ErrorMessages errors, JsonMapper jsonMapper) {
        this.game = game;
        this.errors = errors;
        this.jsonMapper = jsonMapper;
    }

    @ModelAttribute
    void addDefaults(Model model) {
        model.addAttribute("maxLength", WordGame.MAX_LENGTH);
        model.addAttribute("maxBlanks", WordGame.MAX_BLANKS);
        model.addAttribute("maxAnswerLength", WordGame.MAX_ANSWER_LENGTH);
        model.addAttribute("blanks", DEFAULT_BLANKS);
    }

    @GetMapping
    public String start() {
        return VIEW;
    }

    // Reloading or changing the language in the middle of a game starts a new one
    @GetMapping({"/play", "/result"})
    public String restart() {
        return "redirect:/game";
    }

    @PostMapping("/play")
    public String play(@RequestParam(defaultValue = "") String text,
                       @RequestParam(defaultValue = "" + DEFAULT_BLANKS) String blanks,
                       @RequestParam(defaultValue = "false") boolean story,
                       Model model, HttpServletResponse response, Locale locale) {
        Language language = Language.of(locale);
        try {
            int count = ErrorMessages.parseNumber(blanks, "error.game");
            model.addAttribute("blanks", count);
            model.addAttribute("puzzle", story
                    ? game.createFromRandomStory(count, language) : game.create(normalize(text), count, language));
        } catch (RuntimeException e) {
            model.addAttribute("text", text);
            errors.show(e, model, response, locale);
        }
        return VIEW;
    }

    // The map keeps answers whole; a List parameter would split them at commas
    @PostMapping("/result")
    public String result(@RequestParam MultiValueMap<String, String> form,
                         Model model, HttpServletResponse response, Locale locale) {
        Language language = Language.of(locale);
        String text = normalize(form.getOrDefault("text", List.of("")).getFirst());
        List<String> answers = form.getOrDefault("answer", List.of());
        try {
            List<Integer> chosen = form.getOrDefault("token", List.of()).stream()
                    .map(value -> ErrorMessages.parseNumber(value, "error.game")).distinct().toList();
            Puzzle puzzle = game.restore(text, chosen, language);
            try {
                Solution solution = game.solve(text, chosen, answers, language);
                model.addAttribute("treeJson", jsonMapper.writeValueAsString(solution.syntaxTree()));
                model.addAttribute("solution", solution);
                model.addAttribute("text", text);
                model.addAttribute("blanks", chosen.size());
            } catch (RuntimeException e) {
                model.addAttribute("puzzle", puzzle);
                model.addAttribute("answers", answers);
                errors.show(e, model, response, locale);
            }
        } catch (RuntimeException e) {
            errors.show(e, model, response, locale);
        }
        return VIEW;
    }

    private static String normalize(String text) {
        return text.replace("\r\n", "\n").strip();
    }
}
