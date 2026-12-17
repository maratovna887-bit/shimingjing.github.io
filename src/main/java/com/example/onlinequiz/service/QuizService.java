package com.example.onlinequiz.service;

import com.example.onlinequiz.model.*;
import com.example.onlinequiz.repository.*;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class QuizService {
    public record Quiz(String key, String title, String description, String icon) {}
    public static final List<Quiz> QUIZZES = List.of(
            new Quiz("java", "Java негіздері", "Айнымалылар, циклдер және кластар.", "J"),
            new Quiz("spring", "Spring және веб", "MVC, дерекқор және веб-қосымшаның құрылымы.", "S"));

    private final QuestionRepository questions;
    private final ResultRepository results;
    private final UserRepository users;

    public QuizService(QuestionRepository questions, ResultRepository results, UserRepository users) {
        this.questions = questions;
        this.results = results;
        this.users = users;
    }

    public Quiz findQuiz(String key) {
        return QUIZZES.stream().filter(quiz -> quiz.key().equals(key)).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public long countQuestions(String key) {
        return questions.countByCategory(key);
    }

    public List<Question> loadQuestions(String key) {
        return questions.findByCategoryOrderByIdAsc(key);
    }

    @Transactional
    public Result grade(String email, String quizTitle, Map<String, String> answerKey,
                        Map<String, String> submitted) {
        int score = 0;
        for (var answer : answerKey.entrySet()) {
            if (answer.getValue().equals(submitted.get(answer.getKey()))) {
                score++;
            }
        }
        User user = users.findByEmail(email).orElseThrow();
        return results.save(new Result(user, quizTitle, score, answerKey.size(), Instant.now()));
    }

    public List<Result> history(String email) {
        return results.findByUserEmailOrderByIdDesc(email);
    }

    public Result result(Long id, String email) {
        return results.findByIdAndUserEmail(id, email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
