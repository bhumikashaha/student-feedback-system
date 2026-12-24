package com.institute.feedback.service.impl;

import com.institute.feedback.dto.RatingStatDTO;
import com.institute.feedback.entity.Department;
import com.institute.feedback.entity.Role;
import com.institute.feedback.entity.Subject;
import com.institute.feedback.entity.Teacher;
import com.institute.feedback.entity.User;
import com.institute.feedback.exception.BusinessRuleException;
import com.institute.feedback.exception.ResourceNotFoundException;
import com.institute.feedback.repository.*;
import com.institute.feedback.service.PrincipalService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class PrincipalServiceImpl implements PrincipalService {

    private final DepartmentRepository departmentRepository;
    private final TeacherRepository teacherRepository;
    private final SubjectRepository subjectRepository;
    private final SubjectAllocationRepository allocationRepository;
    private final FeedbackResponseRepository responseRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public PrincipalServiceImpl(DepartmentRepository departmentRepository,
                                TeacherRepository teacherRepository,
                                SubjectRepository subjectRepository,
                                SubjectAllocationRepository allocationRepository,
                                FeedbackResponseRepository responseRepository,
                                UserRepository userRepository,
                                PasswordEncoder passwordEncoder) {
        this.departmentRepository = departmentRepository;
        this.teacherRepository = teacherRepository;
        this.subjectRepository = subjectRepository;
        this.allocationRepository = allocationRepository;
        this.responseRepository = responseRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public Double getOverallInstituteAverage(String academicYear, Integer semester) {
        Double avg = responseRepository.findOverallAverageRating(academicYear, semester);
        return avg != null ? Math.round(avg * 100.0) / 100.0 : 0.0;
    }

    @Override
    public List<RatingStatDTO> getDepartmentWiseRatings(String academicYear, Integer semester) {
        return responseRepository.findDepartmentWiseRatings(academicYear, semester);
    }

    @Override
    public List<RatingStatDTO> getTopPerformingTeachers(String academicYear, Integer semester, int limit) {
        List<RatingStatDTO> all = responseRepository.findTeacherRatings(null, academicYear, semester);
        return all.stream().limit(limit).toList();
    }

    @Override
    public List<RatingStatDTO> getLowestPerformingTeachers(String academicYear, Integer semester, int limit) {
        List<RatingStatDTO> all = new ArrayList<>(responseRepository.findTeacherRatings(null, academicYear, semester));
        Collections.reverse(all);
        return all.stream().limit(limit).toList();
    }

    @Override
    public Department getDepartmentById(Long deptId) {
        return departmentRepository.findById(deptId)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
    }

    @Override
    public List<RatingStatDTO> getDepartmentTeachers(Long deptId, String academicYear, Integer semester) {
        getDepartmentById(deptId);
        return responseRepository.findTeacherRatings(deptId, academicYear, semester);
    }

    @Override
    public Teacher getTeacherById(Long teacherId) {
        return teacherRepository.findById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));
    }

    @Override
    public List<RatingStatDTO> getTeacherSubjects(Long deptId, Long teacherId, String academicYear, Integer semester) {
        return responseRepository.findSubjectRatings(deptId, teacherId, academicYear, semester);
    }

    @Override
    public Subject getSubjectById(Long subjectId) {
        return subjectRepository.findById(subjectId)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));
    }

    @Override
    public List<RatingStatDTO> getQuestionBreakdown(Long deptId, Long teacherId, Long subjectId, String academicYear, Integer semester) {
        return responseRepository.findQuestionRatings(deptId, teacherId, subjectId, academicYear, semester);
    }

    @Override
    public List<String> getAcademicYears() {
        return allocationRepository.findDistinctAcademicYears();
    }

    @Override
    public List<Integer> getSemesters() {
        return allocationRepository.findDistinctSemesters();
    }

    @Override
    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }

    @Override
    @Transactional
    public Department createDepartment(String name) {
        String cleaned = name != null ? name.trim() : "";
        if (cleaned.isEmpty()) {
            throw new BusinessRuleException("Department name is required.");
        }
        boolean exists = departmentRepository.findAll().stream()
                .anyMatch(d -> d.getName() != null && d.getName().equalsIgnoreCase(cleaned));
        if (exists) {
            throw new BusinessRuleException("Department already exists: " + cleaned);
        }
        return departmentRepository.save(new Department(cleaned));
    }

    @Override
    public List<Subject> getAllSubjects() {
        return subjectRepository.findAll();
    }

    @Override
    @Transactional
    public Subject createSubject(Long departmentId, String name, String code, Integer semester) {
        if (departmentId == null) {
            throw new BusinessRuleException("Please select a department.");
        }
        Department dept = getDepartmentById(departmentId);

        String cleanName = name != null ? name.trim() : "";
        String cleanCode = code != null ? code.trim().toUpperCase() : "";

        if (cleanName.isEmpty()) {
            throw new BusinessRuleException("Course/Subject name is required.");
        }
        if (cleanCode.isEmpty()) {
            throw new BusinessRuleException("Course/Subject code is required.");
        }
        if (semester == null || semester < 1 || semester > 8) {
            throw new BusinessRuleException("Semester must be between 1 and 8.");
        }

        boolean codeExists = subjectRepository.findAll().stream()
                .anyMatch(s -> s.getCode() != null && s.getCode().equalsIgnoreCase(cleanCode));
        if (codeExists) {
            throw new BusinessRuleException("Course/Subject code already exists: " + cleanCode);
        }

        Subject subject = new Subject(cleanName, cleanCode, semester, dept);
        return subjectRepository.save(subject);
    }

    @Override
    @Transactional
    public User createHod(String username, String rawPassword, String fullName, String email, Long departmentId) {
        String cleanUsername = username != null ? username.trim() : "";
        String cleanName = fullName != null ? fullName.trim() : "";
        String cleanEmail = email != null ? email.trim() : "";
        String cleanPassword = rawPassword != null ? rawPassword.trim() : "";

        if (cleanUsername.isEmpty()) {
            throw new BusinessRuleException("HOD username is required.");
        }
        if (cleanPassword.length() < 4) {
            throw new BusinessRuleException("Password must be at least 4 characters.");
        }
        if (cleanName.isEmpty()) {
            throw new BusinessRuleException("HOD full name is required.");
        }
        if (cleanEmail.isEmpty()) {
            throw new BusinessRuleException("HOD email is required.");
        }
        if (departmentId == null) {
            throw new BusinessRuleException("Please select a department for the HOD.");
        }
        if (userRepository.existsByUsername(cleanUsername)) {
            throw new BusinessRuleException("Username already exists: " + cleanUsername);
        }
        if (userRepository.existsByEmail(cleanEmail)) {
            throw new BusinessRuleException("Email already exists: " + cleanEmail);
        }

        Department department = getDepartmentById(departmentId);
        String encodedPassword = passwordEncoder.encode(cleanPassword);

        User hod = new User(cleanUsername, encodedPassword, cleanName, cleanEmail, Role.HOD, department);
        return userRepository.save(hod);
    }

    @Override
    public List<User> getHodUsers() {
        return userRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.HOD)
                .toList();
    }
}