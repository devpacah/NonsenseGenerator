package com.NonSenseGenerator.controller;

import com.NonSenseGenerator.client.ServiceUnavailableException;
import com.NonSenseGenerator.model.AnalysisResult;
import com.NonSenseGenerator.model.GenerationType;
import com.NonSenseGenerator.model.Template;
import com.NonSenseGenerator.service.NonsenseService;
import com.NonSenseGenerator.service.UserInputException;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import tools.jackson.databind.json.JsonMapper;

import java.util.Locale;

@Controller
public class HomeController {

    private static final Logger logger = LoggerFactory.getLogger(HomeController.class);
    private static final String VIEW = "index";

    private final NonsenseService service;
    private final JsonMapper jsonMapper;

    public HomeController(NonsenseService service, JsonMapper jsonMapper) {
        this.service = service;
        this.jsonMapper = jsonMapper;
    }

    @ModelAttribute
    void addDefaults(Model model) {
        model.addAttribute("templates", Template.values());
        model.addAttribute("maxLength", NonsenseService.MAX_LENGTH);
        model.addAttribute("selectedType", GenerationType.TEMPLATE);
        model.addAttribute("selectedTemplate", Template.TEMPLATE_1);
    }

    @GetMapping("/")
    public String showForm() {
        return VIEW;
    }

    @PostMapping("/")
    public String generate(@RequestParam(defaultValue = "") String text,
                           @RequestParam(defaultValue = "") String generationType,
                           @RequestParam(defaultValue = "") String template,
                           Model model, HttpServletResponse response) {
        // Browsers send line breaks as two characters but count them as one
        String normalized = text.replace("\r\n", "\n");
        model.addAttribute("text", normalized);
        try {
            GenerationType type = parse(GenerationType.class, generationType, "generation type");
            model.addAttribute("selectedType", type);
            Template chosen = null;
            if (type == GenerationType.TEMPLATE) {
                chosen = parse(Template.class, template, "template");
                model.addAttribute("selectedTemplate", chosen);
            }

            AnalysisResult result = service.process(normalized, type, chosen);
            model.addAttribute("result", result);
            model.addAttribute("treeJson", jsonMapper.writeValueAsString(result.syntaxTree()));
        } catch (UserInputException e) {
            showError(model, response, HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (ServiceUnavailableException e) {
            logger.error("{} Cause: {}", e.getMessage(), String.valueOf(e.getCause()));
            showError(model, response, HttpStatus.SERVICE_UNAVAILABLE, e.getMessage());
        } catch (RuntimeException e) {
            logger.error("Unexpected error", e);
            showError(model, response, HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong. Please try again.");
        }
        return VIEW;
    }

    private static void showError(Model model, HttpServletResponse response, HttpStatus status, String message) {
        response.setStatus(status.value());
        model.addAttribute("errorMessage", message);
    }

    private static <E extends Enum<E>> E parse(Class<E> type, String value, String name) {
        try {
            return Enum.valueOf(type, value.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new UserInputException("Please choose a valid " + name);
        }
    }
}
