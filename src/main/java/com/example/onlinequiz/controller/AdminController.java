package com.example.onlinequiz.controller;

import com.example.onlinequiz.model.Question;
import com.example.onlinequiz.repository.QuestionRepository;
import com.example.onlinequiz.service.QuizService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/questions")
public class AdminController {
    public record QuestionForm(
            @NotBlank @Pattern(regexp = "java|spring") String category,
            @NotBlank @Size(max = 500) String questionText,
            @NotBlank @Size(max = 255) String optionA,
            @NotBlank @Size(max = 255) String optionB,
            @NotBlank @Size(max = 255) String optionC,
            @NotBlank @Size(max = 255) String optionD,
            @NotBlank @Pattern(regexp = "[A-D]") String correctAnswer) {

        Question toQuestion() {
            return new Question(category, questionText.strip(), optionA.strip(), optionB.strip(),
                    optionC.strip(), optionD.strip(), correctAnswer, null);
        }
    }

    private final QuestionRepository questions;

    public AdminController(QuestionRepository questions) {
        this.questions = questions;
    }

    @ModelAttribute("quizzes")
    public Object quizzes() {
        return QuizService.QUIZZES;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("questions", questions.findAllByOrderByIdAsc());
        return "admin/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("questionForm", new QuestionForm("java", "", "", "", "", "", "A"));
        return "admin/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute QuestionForm questionForm, BindingResult errors,
                         RedirectAttributes flash) {
        if (errors.hasErrors()) {
            return "admin/form";
        }
        questions.save(questionForm.toQuestion());
        flash.addFlashAttribute("notice", "Жаңа сұрақ қосылды.");
        return "redirect:/admin/questions";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Question q = find(id);
        model.addAttribute("questionId", id);
        model.addAttribute("questionForm", new QuestionForm(q.getCategory(), q.getQuestionText(),
                q.getOptionA(), q.getOptionB(), q.getOptionC(), q.getOptionD(), q.getCorrectAnswer()));
        return "admin/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute QuestionForm questionForm,
                         BindingResult errors, Model model, RedirectAttributes flash) {
        Question q = find(id);
        if (errors.hasErrors()) {
            model.addAttribute("questionId", id);
            return "admin/form";
        }
        q.update(questionForm.toQuestion());
        questions.save(q);
        flash.addFlashAttribute("notice", "Сұрақ жаңартылды.");
        return "redirect:/admin/questions";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes flash) {
        questions.delete(find(id));
        flash.addFlashAttribute("notice", "Сұрақ жойылды.");
        return "redirect:/admin/questions";
    }

    private Question find(Long id) {
        return questions.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
