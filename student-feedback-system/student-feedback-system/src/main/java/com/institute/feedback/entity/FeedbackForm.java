package com.institute.feedback.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

@Entity
@Table(name = "feedback_forms")
public class FeedbackForm {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "allocation_id", nullable = false)
    private SubjectAllocation allocation;

    @NotBlank(message = "Form title is required")
    @Column(nullable = false, length = 150)
    private String title;

    @NotNull(message = "Open date is required")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(name = "open_date", nullable = false)
    private LocalDate openDate;

    @NotNull(message = "Close date is required")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(name = "close_date", nullable = false)
    private LocalDate closeDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FormStatus status = FormStatus.DRAFT;

    public FeedbackForm() {}

    public FeedbackForm(SubjectAllocation allocation, String title, LocalDate openDate, LocalDate closeDate, FormStatus status) {
        this.allocation = allocation;
        this.title = title;
        this.openDate = openDate;
        this.closeDate = closeDate;
        this.status = status;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public SubjectAllocation getAllocation() { return allocation; }
    public void setAllocation(SubjectAllocation allocation) { this.allocation = allocation; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public LocalDate getOpenDate() { return openDate; }
    public void setOpenDate(LocalDate openDate) { this.openDate = openDate; }
    public LocalDate getCloseDate() { return closeDate; }
    public void setCloseDate(LocalDate closeDate) { this.closeDate = closeDate; }
    public FormStatus getStatus() { return status; }
    public void setStatus(FormStatus status) { this.status = status; }
}
