package com.institute.feedback.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "students")
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @NotBlank(message = "Roll number is required")
    @Column(name = "roll_no", nullable = false, unique = true, length = 30)
    private String rollNo;

    @NotNull(message = "Semester is required")
    @Min(1)
    @Max(8)
    @Column(nullable = false)
    private Integer semester;

    @NotBlank(message = "Section is required")
    @Column(nullable = false, length = 10)
    private String section;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    public Student() {}

    public Student(User user, String rollNo, Integer semester, String section, Department department) {
        this.user = user;
        this.rollNo = rollNo;
        this.semester = semester;
        this.section = section;
        this.department = department;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getRollNo() { return rollNo; }
    public void setRollNo(String rollNo) { this.rollNo = rollNo; }
    public Integer getSemester() { return semester; }
    public void setSemester(Integer semester) { this.semester = semester; }
    public String getSection() { return section; }
    public void setSection(String section) { this.section = section; }
    public Department getDepartment() { return department; }
    public void setDepartment(Department department) { this.department = department; }
}
