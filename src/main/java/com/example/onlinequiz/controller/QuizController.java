package com.example.onlinequiz.controller;

import com.example.onlinequiz.model.Question;
import com.example.onlinequiz.service.QuizService;
import jakarta.servlet.http.HttpSession;
import java.io.Serializable;
import java.security.Principal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.WebUtils;

@Controller
public class QuizController {
    public record QuizCard(QuizService.Quiz quiz, long count) {}
    private record Attempt(String token, String email, Map<String, String> answers) implements Serializable {}

    private final QuizService quizzes;

    public QuizController(QuizService quizzes) {
        this.quizzes = quizzes;
    }

    @GetMapping("/quizzes")
    public String catalog(Model model) {
        model.addAttribute("cards", QuizService.QUIZZES.stream()
                .map(quiz -> new QuizCard(quiz, quizzes.countQuestions(quiz.key()))).toList());
        return "quizzes";
    }

    @GetMapping("/quiz")
    public String quizShortcut() {
        return "redirect:/quizzes";
    }

    @GetMapping("/quiz/{key}")
    public String start(@PathVariable String key, Principal principal, HttpSession session, Model model) {
        var quiz = quizzes.findQuiz(key);
        List<Question> questions = quizzes.loadQuestions(key);
        model.addAttribute("quiz", quiz);
        model.addAttribute("questions", questions);
        if (!questions.isEmpty()) {
            Map<String, String> answers = new LinkedHashMap<>();
            questions.forEach(question -> answers.put("q" + question.getId(), question.getCorrectAnswer()));
            String token = UUID.randomUUID().toString();
            synchronized (WebUtils.getSessionMutex(session)) {
                session.setAttribute("attempt:" + key, new Attempt(token, principal.getName(), answers));
            }
            model.addAttribute("token", token);
        }
        return "quiz";
    }

    @PostMapping("/quiz/{key}")
    public String submit(@PathVariable String key, @RequestParam Map<String, String> submitted,
                         Principal principal, HttpSession session, RedirectAttributes flash) {
        var quiz = quizzes.findQuiz(key);
        String attribute = "attempt:" + key;
        synchronized (WebUtils.getSessionMutex(session)) {
            Attempt attempt = (Attempt) session.getAttribute(attribute);
            if (attempt == null || !attempt.token().equals(submitted.get("token"))
                    || !attempt.email().equals(principal.getName())) {
                flash.addFlashAttribute("notice", "Тестті қайта ашып, жауаптарыңызды жіберіңіз.");
                return "redirect:/quizzes";
            }
            var result = quizzes.grade(principal.getName(), quiz.title(), attempt.answers(), submitted);
            session.removeAttribute(attribute);
            return "redirect:/results/" + result.getId();
        }
    }

    @GetMapping("/results")
    public String history(Principal principal, Model model) {
        model.addAttribute("results", quizzes.history(principal.getName()));
        return "history";
    }

    @GetMapping("/results/{id}")
    public String result(@PathVariable Long id, Principal principal, Model model) {
        model.addAttribute("result", quizzes.result(id, principal.getName()));
        return "result";
    }
}
