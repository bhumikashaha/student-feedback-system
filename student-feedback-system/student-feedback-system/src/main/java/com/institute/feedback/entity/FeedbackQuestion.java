package com.institute.feedback.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "feedback_questions")
public class FeedbackQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "question_text", nullable = false, length = 500)
    private String questionText;

    @Column(nullable = false)
    private Boolean active = true;

    public FeedbackQuestion() {}

    public FeedbackQuestion(String questionText, Boolean active) {
        this.questionText = questionText;
        this.active = active;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getQuestionText() { return questionText; }
    public void setQuestionText(String questionText) { this.questionText = questionText; }
    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
}
