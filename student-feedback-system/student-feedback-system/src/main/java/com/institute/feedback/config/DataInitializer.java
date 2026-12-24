package com.institute.feedback.config;

import com.institute.feedback.entity.*;
import com.institute.feedback.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
public class DataInitializer implements CommandLineRunner {

    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;
    private final TeacherRepository teacherRepository;
    private final SubjectRepository subjectRepository;
    private final StudentRepository studentRepository;
    private final SubjectAllocationRepository allocationRepository;
    private final FeedbackFormRepository formRepository;
    private final FeedbackQuestionRepository questionRepository;
    private final FeedbackResponseRepository responseRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(DepartmentRepository departmentRepository,
                           UserRepository userRepository,
                           TeacherRepository teacherRepository,
                           SubjectRepository subjectRepository,
                           StudentRepository studentRepository,
                           SubjectAllocationRepository allocationRepository,
                           FeedbackFormRepository formRepository,
                           FeedbackQuestionRepository questionRepository,
                           FeedbackResponseRepository responseRepository,
                           PasswordEncoder passwordEncoder) {
        this.departmentRepository = departmentRepository;
        this.userRepository = userRepository;
        this.teacherRepository = teacherRepository;
        this.subjectRepository = subjectRepository;
        this.studentRepository = studentRepository;
        this.allocationRepository = allocationRepository;
        this.formRepository = formRepository;
        this.questionRepository = questionRepository;
        this.responseRepository = responseRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (departmentRepository.count() > 0) {
            return;
        }

        // 1. Create Principal
        User principal = new User(
                "principal",
                passwordEncoder.encode("principal123"),
                "Dr. Rajeshwar Kulkarni",
                "principal@institute.edu",
                Role.PRINCIPAL,
                null
        );
        userRepository.save(principal);

        // 2. Create 10 Default Feedback Questions
        List<String> defaultQuestions = List.of(
                "The instructor clearly explained course objectives, syllabus, and grading criteria.",
                "The instructor demonstrated thorough mastery and command of the subject matter.",
                "Lectures were well-structured, organized, and delivered with clarity.",
                "The instructor encouraged student participation, questions, and critical thinking.",
                "Real-world examples and practical applications were effectively integrated into lectures.",
                "The instructor maintained punctuality and utilized class time efficiently.",
                "Course materials, notes, and references provided were helpful and up-to-date.",
                "Assessments, assignments, and exams accurately reflected the topics taught.",
                "The instructor was accessible outside class hours and responsive to student doubts.",
                "Overall, the teaching quality enhanced my understanding and interest in the subject."
        );
        List<FeedbackQuestion> savedQuestions = new ArrayList<>();
        for (String qText : defaultQuestions) {
            savedQuestions.add(questionRepository.save(new FeedbackQuestion(qText, true)));
        }

        // 3. Create 3 Departments
        String[][] deptConfigs = {
                {"Computer Science & Engineering", "cse", "CS"},
                {"Electronics & Telecommunication", "entc", "EC"},
                {"Mechanical Engineering", "mech", "ME"}
        };

        String[][] subjectNamesByDept = {
                {"Data Structures & Algorithms", "Operating Systems", "Database Management Systems", "Computer Networks", "Software Engineering"},
                {"Digital Signal Processing", "Microcontrollers & Embedded Systems", "Analog Communication", "VLSI Design", "Control Systems"},
                {"Thermodynamics", "Fluid Mechanics", "Strength of Materials", "Machine Design", "Manufacturing Processes"}
        };

        Random random = new Random(42);

        for (int dIdx = 0; dIdx < deptConfigs.length; dIdx++) {
            String deptName = deptConfigs[dIdx][0];
            String shortCode = deptConfigs[dIdx][1];
            String prefix = deptConfigs[dIdx][2];

            Department dept = departmentRepository.save(new Department(deptName));

            // 1 HOD per department
            User hodUser = new User(
                    "hod_" + shortCode,
                    passwordEncoder.encode("hod123"),
                    "Prof. HOD " + prefix,
                    "hod." + shortCode + "@institute.edu",
                    Role.HOD,
                    dept
            );
            userRepository.save(hodUser);

            // 5 Teachers per department
            List<Teacher> deptTeachers = new ArrayList<>();
            for (int t = 1; t <= 5; t++) {
                Teacher teacher = new Teacher(
                        "Prof. " + prefix + " Faculty " + t,
                        shortCode + ".teacher" + t + "@institute.edu",
                        dept
                );
                deptTeachers.add(teacherRepository.save(teacher));
            }

            // 5 Subjects per department (Sem 3 & Sem 5)
            List<Subject> deptSubjects = new ArrayList<>();
            for (int s = 0; s < 5; s++) {
                int sem = (s < 3) ? 3 : 5;
                Subject subject = new Subject(
                        subjectNamesByDept[dIdx][s],
                        prefix + (301 + s),
                        sem,
                        dept
                );
                deptSubjects.add(subjectRepository.save(subject));
            }

            // 10 Students per department (5 in Sem 3 Sec A, 5 in Sem 5 Sec A)
            List<Student> sem3Students = new ArrayList<>();
            List<Student> sem5Students = new ArrayList<>();
            for (int st = 1; st <= 10; st++) {
                int sem = (st <= 5) ? 3 : 5;
                String username = "stu_" + shortCode + st;
                User stuUser = new User(
                        username,
                        passwordEncoder.encode("student123"),
                        prefix + " Student " + st,
                        username + "@institute.edu",
                        Role.STUDENT,
                        dept
                );
                Student student = new Student(
                        stuUser,
                        prefix + "2026" + String.format("%03d", st),
                        sem,
                        "A",
                        dept
                );
                Student savedStudent = studentRepository.save(student);
                if (sem == 3) {
                    sem3Students.add(savedStudent);
                } else {
                    sem5Students.add(savedStudent);
                }
            }

            // Allocate subjects to teachers and publish feedback forms with initial sample responses
            for (int i = 0; i < deptSubjects.size(); i++) {
                Subject subj = deptSubjects.get(i);
                Teacher teacher = deptTeachers.get(i);
                SubjectAllocation alloc = allocationRepository.save(
                        new SubjectAllocation(subj, teacher, "2026-27", subj.getSemester(), "A")
                );

                FeedbackForm form = formRepository.save(
                        new FeedbackForm(
                                alloc,
                                "Mid-Sem Feedback: " + subj.getName() + " (" + subj.getCode() + ")",
                                LocalDate.now().minusDays(5),
                                LocalDate.now().plusDays(15),
                                FormStatus.PUBLISHED
                        )
                );

                // Seed responses for first 3 students of the corresponding semester (leave 2 pending for testing)
                List<Student> targetStudents = (subj.getSemester() == 3) ? sem3Students : sem5Students;
                for (int rIdx = 0; rIdx < 3; rIdx++) {
                    Student responder = targetStudents.get(rIdx);
                    FeedbackResponse resp = new FeedbackResponse(
                            form,
                            responder,
                            "Clear explanations and well-paced sessions for " + subj.getCode() + ".",
                            LocalDateTime.now().minusDays(1)
                    );
                    for (FeedbackQuestion q : savedQuestions) {
                        int baseScore = 3 + ((dIdx + i + rIdx) % 2) + (random.nextInt(2));
                        if (baseScore > 5) baseScore = 5;
                        resp.addAnswer(new FeedbackAnswer(q, baseScore));
                    }
                    responseRepository.save(resp);
                }
            }
        }
    }
}
