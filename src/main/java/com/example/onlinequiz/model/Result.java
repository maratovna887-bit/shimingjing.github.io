package com.example.onlinequiz.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "results")
public class Result {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 100)
    private String quizTitle;

    @Column(nullable = false)
    private int score;

    @Column(nullable = false)
    private int totalQuestions;

    @Column(nullable = false)
    private Instant completedAt;

    protected Result() {}

    public Result(User user, String quizTitle, int score, int totalQuestions, Instant completedAt) {
        this.user = user;
        this.quizTitle = quizTitle;
        this.score = score;
        this.totalQuestions = totalQuestions;
        this.completedAt = completedAt;
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public String getQuizTitle() { return quizTitle; }
    public int getScore() { return score; }
    public int getTotalQuestions() { return totalQuestions; }
    public Instant getCompletedAt() { return completedAt; }

    public int getIncorrect() { return totalQuestions - score; }
    public int getPercent() { return (int) Math.round(100.0 * score / totalQuestions); }
}

