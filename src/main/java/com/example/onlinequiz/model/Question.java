package com.example.onlinequiz.model;

import jakarta.persistence.*;

@Entity
@Table(name = "questions")
public class Question {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String category;

    @Column(nullable = false, length = 500)
    private String questionText;

    @Column(name = "option_a", nullable = false, length = 255)
    private String optionA;

    @Column(name = "option_b", nullable = false, length = 255)
    private String optionB;

    @Column(name = "option_c", nullable = false, length = 255)
    private String optionC;

    @Column(name = "option_d", nullable = false, length = 255)
    private String optionD;

    @Column(nullable = false, length = 1)
    private String correctAnswer;

    @Column(length = 40, unique = true)
    private String seedKey;

    protected Question() {}

    public Question(String category, String questionText, String optionA, String optionB, String optionC, String optionD, String correctAnswer, String seedKey) {
        this.category = category;
        this.questionText = questionText;
        this.optionA = optionA;
        this.optionB = optionB;
        this.optionC = optionC;
        this.optionD = optionD;
        this.correctAnswer = correctAnswer;
        this.seedKey = seedKey;
    }

    public Long getId() { return id; }
    public String getCategory() { return category; }
    public String getQuestionText() { return questionText; }
    public String getOptionA() { return optionA; }
    public String getOptionB() { return optionB; }
    public String getOptionC() { return optionC; }
    public String getOptionD() { return optionD; }
    public String getCorrectAnswer() { return correctAnswer; }
    public String getSeedKey() { return seedKey; }

    public void update(Question question) {
        category = question.category;
        questionText = question.questionText;
        optionA = question.optionA;
        optionB = question.optionB;
        optionC = question.optionC;
        optionD = question.optionD;
        correctAnswer = question.correctAnswer;
    }
}

