package com.institute.feedback.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "subject_allocations", uniqueConstraints = {
    @UniqueConstraint(name = "uk_alloc_unique", columnNames = {"subject_id", "academic_year", "semester", "section"})
})
public class SubjectAllocation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "teacher_id", nullable = false)
    private Teacher teacher;

    @NotBlank(message = "Academic year is required")
    @Column(name = "academic_year", nullable = false, length = 20)
    private String academicYear;

    @NotNull(message = "Semester is required")
    @Min(1)
    @Max(8)
    @Column(nullable = false)
    private Integer semester;

    @NotBlank(message = "Section is required")
    @Column(nullable = false, length = 10)
    private String section;

    public SubjectAllocation() {}

    public SubjectAllocation(Subject subject, Teacher teacher, String academicYear, Integer semester, String section) {
        this.subject = subject;
        this.teacher = teacher;
        this.academicYear = academicYear;
        this.semester = semester;
        this.section = section;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Subject getSubject() { return subject; }
    public void setSubject(Subject subject) { this.subject = subject; }
    public Teacher getTeacher() { return teacher; }
    public void setTeacher(Teacher teacher) { this.teacher = teacher; }
    public String getAcademicYear() { return academicYear; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }
    public Integer getSemester() { return semester; }
    public void setSemester(Integer semester) { this.semester = semester; }
    public String getSection() { return section; }
    public void setSection(String section) { this.section = section; }
}
