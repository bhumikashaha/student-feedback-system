package com.institute.feedback.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "feedback_responses", uniqueConstraints = {
    @UniqueConstraint(name = "uk_form_student", columnNames = {"form_id", "student_id"})
})
public class FeedbackResponse {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "form_id", nullable = false)
    private FeedbackForm form;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(columnDefinition = "TEXT")
    private String comment;

    @Column(name = "submitted_at", nullable = false)
    private LocalDateTime submittedAt;

    @OneToMany(mappedBy = "response", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<FeedbackAnswer> answers = new ArrayList<>();

    public FeedbackResponse() {}

    public FeedbackResponse(FeedbackForm form, Student student, String comment, LocalDateTime submittedAt) {
        this.form = form;
        this.student = student;
        this.comment = comment;
        this.submittedAt = submittedAt;
    }

    public void addAnswer(FeedbackAnswer answer) {
        answers.add(answer);
        answer.setResponse(this);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public FeedbackForm getForm() { return form; }
    public void setForm(FeedbackForm form) { this.form = form; }
    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }
    public List<FeedbackAnswer> getAnswers() { return answers; }
    public void setAnswers(List<FeedbackAnswer> answers) { this.answers = answers; }
}
