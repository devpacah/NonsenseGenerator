package com.NonSenseGenerator.controller;

import com.NonSenseGenerator.generation.Dataset;
import com.NonSenseGenerator.generation.Template;
import com.NonSenseGenerator.model.AnalysisResult;
import com.NonSenseGenerator.model.GenerationType;
import com.NonSenseGenerator.model.Language;
import com.NonSenseGenerator.model.Theme;
import com.NonSenseGenerator.service.NonsenseService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import tools.jackson.databind.json.JsonMapper;

import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** The sentence generator. */
@Controller
public class HomeController {

    private static final String VIEW = "index";

    private final NonsenseService service;
    private final Dataset dataset;
    private final ErrorMessages errors;
    private final JsonMapper jsonMapper;

    HomeController(NonsenseService service, Dataset dataset, ErrorMessages errors, JsonMapper jsonMapper) {
        this.service = service;
        this.dataset = dataset;
        this.errors = errors;
        this.jsonMapper = jsonMapper;
    }

    @ModelAttribute
    void addDefaults(Model model, Locale locale) {
        Map<Theme, List<Template>> templates = new EnumMap<>(Theme.class);
        for (Theme theme : Theme.values()) {
            templates.put(theme, dataset.templates(Language.of(locale), theme));
        }
        model.addAttribute("templates", templates);
        model.addAttribute("themes", Theme.values());
        model.addAttribute("maxLength", NonsenseService.MAX_LENGTH);
        model.addAttribute("selectedType", GenerationType.TEMPLATE);
        model.addAttribute("selectedTemplate", 1);
        model.addAttribute("selectedTheme", Theme.SPACE);
    }

    @GetMapping("/")
    public String showForm() {
        return VIEW;
    }

    @PostMapping("/")
    public String generate(@RequestParam(defaultValue = "") String text,
                           @RequestParam(defaultValue = "") String generationType,
                           @RequestParam(defaultValue = "") String template,
                           @RequestParam(defaultValue = "SPACE") String theme,
                           Model model, HttpServletResponse response, Locale locale) {
        // Browsers send line breaks as two characters but count them as one
        String normalized = text.replace("\r\n", "\n");
        model.addAttribute("text", normalized);
        try {
            GenerationType type = ErrorMessages.parse(GenerationType.class, generationType, "error.type");
            model.addAttribute("selectedType", type);
            Theme chosenTheme = ErrorMessages.parse(Theme.class, theme, "error.theme");
            model.addAttribute("selectedTheme", chosenTheme);
            int templateId = 0;
            if (type == GenerationType.TEMPLATE) {
                templateId = ErrorMessages.parseNumber(template, "error.template");
                model.addAttribute("selectedTemplate", templateId);
            }

            AnalysisResult result = service.process(normalized, type, templateId, chosenTheme, Language.of(locale));
            model.addAttribute("treeJson", jsonMapper.writeValueAsString(result.syntaxTree()));
            model.addAttribute("result", result);
        } catch (RuntimeException e) {
            errors.show(e, model, response, locale);
        }
        return VIEW;
    }
}
