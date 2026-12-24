package com.institute.feedback.service.impl;

import com.institute.feedback.dto.RatingStatDTO;
import com.institute.feedback.dto.StudentFormDTO;
import com.institute.feedback.entity.*;
import com.institute.feedback.exception.AccessDeniedDepartmentException;
import com.institute.feedback.exception.BusinessRuleException;
import com.institute.feedback.exception.ResourceNotFoundException;
import com.institute.feedback.repository.*;
import com.institute.feedback.service.HodService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class HodServiceImpl implements HodService {

    private final DepartmentRepository departmentRepository;
    private final TeacherRepository teacherRepository;
    private final SubjectRepository subjectRepository;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final SubjectAllocationRepository allocationRepository;
    private final FeedbackFormRepository formRepository;
    private final FeedbackResponseRepository responseRepository;
    private final PasswordEncoder passwordEncoder;

    public HodServiceImpl(DepartmentRepository departmentRepository,
                          TeacherRepository teacherRepository,
                          SubjectRepository subjectRepository,
                          StudentRepository studentRepository,
                          UserRepository userRepository,
                          SubjectAllocationRepository allocationRepository,
                          FeedbackFormRepository formRepository,
                          FeedbackResponseRepository responseRepository,
                          PasswordEncoder passwordEncoder) {
        this.departmentRepository = departmentRepository;
        this.teacherRepository = teacherRepository;
        this.subjectRepository = subjectRepository;
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.allocationRepository = allocationRepository;
        this.formRepository = formRepository;
        this.responseRepository = responseRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public Department getHodDepartment(Long deptId) {
        if (deptId == null) {
            throw new AccessDeniedDepartmentException("HOD account is not linked to any department.");
        }
        return departmentRepository.findById(deptId)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
    }

    private void verifyDepartmentOwnership(Long hodDeptId, Long targetDeptId) {
        if (hodDeptId == null || !hodDeptId.equals(targetDeptId)) {
            throw new AccessDeniedDepartmentException("Access denied: Record belongs to another department.");
        }
    }

    // Teachers
    @Override
    @Transactional(readOnly = true)
    public List<Teacher> getTeachers(Long deptId) {
        return teacherRepository.findByDepartmentIdOrderByNameAsc(deptId);
    }

    @Override
    @Transactional(readOnly = true)
    public Teacher getTeacher(Long deptId, Long teacherId) {
        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));
        verifyDepartmentOwnership(deptId, teacher.getDepartment().getId());
        return teacher;
    }

    @Override
    public void saveTeacher(Long deptId, Teacher teacher) {
        Department dept = getHodDepartment(deptId);
        if (teacher.getId() != null) {
            Teacher existing = getTeacher(deptId, teacher.getId());
            if (teacherRepository.existsByEmailAndIdNot(teacher.getEmail(), existing.getId())) {
                throw new BusinessRuleException("Email is already registered to another teacher.");
            }
            existing.setName(teacher.getName());
            existing.setEmail(teacher.getEmail());
            teacherRepository.save(existing);
        } else {
            if (teacherRepository.existsByEmail(teacher.getEmail())) {
                throw new BusinessRuleException("Email is already registered to another teacher.");
            }
            teacher.setDepartment(dept);
            teacherRepository.save(teacher);
        }
    }

    @Override
    public void deleteTeacher(Long deptId, Long teacherId) {
        Teacher teacher = getTeacher(deptId, teacherId);
        teacherRepository.delete(teacher);
    }

    // Subjects
    @Override
    @Transactional(readOnly = true)
    public List<Subject> getSubjects(Long deptId) {
        return subjectRepository.findByDepartmentIdOrderBySemesterAscCodeAsc(deptId);
    }

    @Override
    @Transactional(readOnly = true)
    public Subject getSubject(Long deptId, Long subjectId) {
        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));
        verifyDepartmentOwnership(deptId, subject.getDepartment().getId());
        return subject;
    }

    @Override
    public void saveSubject(Long deptId, Subject subject) {
        Department dept = getHodDepartment(deptId);
        if (subject.getId() != null) {
            Subject existing = getSubject(deptId, subject.getId());
            if (subjectRepository.existsByCodeAndIdNot(subject.getCode(), existing.getId())) {
                throw new BusinessRuleException("Subject code already exists.");
            }
            existing.setName(subject.getName());
            existing.setCode(subject.getCode().toUpperCase());
            existing.setSemester(subject.getSemester());
            subjectRepository.save(existing);
        } else {
            if (subjectRepository.existsByCode(subject.getCode())) {
                throw new BusinessRuleException("Subject code already exists.");
            }
            subject.setCode(subject.getCode().toUpperCase());
            subject.setDepartment(dept);
            subjectRepository.save(subject);
        }
    }

    @Override
    public void deleteSubject(Long deptId, Long subjectId) {
        Subject subject = getSubject(deptId, subjectId);
        subjectRepository.delete(subject);
    }

    // Students
    @Override
    @Transactional(readOnly = true)
    public List<Student> getStudents(Long deptId) {
        return studentRepository.findByDepartmentIdOrderBySemesterAscSectionAscRollNoAsc(deptId);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentFormDTO getStudentForm(Long deptId, Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        verifyDepartmentOwnership(deptId, student.getDepartment().getId());
        StudentFormDTO dto = new StudentFormDTO();
        dto.setId(student.getId());
        dto.setFullName(student.getUser().getFullName());
        dto.setUsername(student.getUser().getUsername());
        dto.setEmail(student.getUser().getEmail());
        dto.setRollNo(student.getRollNo());
        dto.setSemester(student.getSemester());
        dto.setSection(student.getSection());
        return dto;
    }

    @Override
    public void saveStudent(Long deptId, StudentFormDTO dto) {
        Department dept = getHodDepartment(deptId);
        if (dto.getId() != null) {
            Student existing = studentRepository.findById(dto.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
            verifyDepartmentOwnership(deptId, existing.getDepartment().getId());

            if (studentRepository.existsByRollNoAndIdNot(dto.getRollNo(), existing.getId())) {
                throw new BusinessRuleException("Roll number already exists.");
            }
            existing.setRollNo(dto.getRollNo().toUpperCase());
            existing.setSemester(dto.getSemester());
            existing.setSection(dto.getSection().toUpperCase());

            User user = existing.getUser();
            user.setFullName(dto.getFullName());
            user.setEmail(dto.getEmail());
            if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
                user.setPassword(passwordEncoder.encode(dto.getPassword()));
            }
            studentRepository.save(existing);
        } else {
            if (dto.getPassword() == null || dto.getPassword().isBlank()) {
                throw new BusinessRuleException("Password is required when creating a new student.");
            }
            if (userRepository.existsByUsername(dto.getUsername())) {
                throw new BusinessRuleException("Username is already taken.");
            }
            if (userRepository.existsByEmail(dto.getEmail())) {
                throw new BusinessRuleException("Email is already registered.");
            }
            if (studentRepository.existsByRollNo(dto.getRollNo())) {
                throw new BusinessRuleException("Roll number already exists.");
            }

            User user = new User(
                    dto.getUsername().trim(),
                    passwordEncoder.encode(dto.getPassword()),
                    dto.getFullName().trim(),
                    dto.getEmail().trim(),
                    Role.STUDENT,
                    dept
            );
            Student student = new Student(
                    user,
                    dto.getRollNo().trim().toUpperCase(),
                    dto.getSemester(),
                    dto.getSection().trim().toUpperCase(),
                    dept
            );
            studentRepository.save(student);
        }
    }

    @Override
    public void deleteStudent(Long deptId, Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        verifyDepartmentOwnership(deptId, student.getDepartment().getId());
        studentRepository.delete(student);
    }

    // Allocations
    @Override
    @Transactional(readOnly = true)
    public List<SubjectAllocation> getAllocations(Long deptId) {
        return allocationRepository.findBySubjectDepartmentIdOrderByAcademicYearDescSemesterAscSectionAsc(deptId);
    }

    @Override
    public void createAllocation(Long deptId, Long subjectId, Long teacherId, String academicYear, Integer semester, String section) {
        Subject subject = getSubject(deptId, subjectId);
        Teacher teacher = getTeacher(deptId, teacherId);
        String cleanSection = section.trim().toUpperCase();
        String cleanYear = academicYear.trim();

        if (allocationRepository.existsBySubjectIdAndAcademicYearAndSemesterAndSection(subjectId, cleanYear, semester, cleanSection)) {
            throw new BusinessRuleException("This subject is already allocated for the selected academic year, semester, and section.");
        }

        SubjectAllocation allocation = new SubjectAllocation(subject, teacher, cleanYear, semester, cleanSection);
        allocationRepository.save(allocation);
    }

    @Override
    public void deleteAllocation(Long deptId, Long allocationId) {
        SubjectAllocation alloc = allocationRepository.findById(allocationId)
                .orElseThrow(() -> new ResourceNotFoundException("Allocation not found"));
        verifyDepartmentOwnership(deptId, alloc.getSubject().getDepartment().getId());
        allocationRepository.delete(alloc);
    }

    // Feedback Forms
    @Override
    @Transactional(readOnly = true)
    public List<FeedbackForm> getFeedbackForms(Long deptId) {
        return formRepository.findByAllocationSubjectDepartmentIdOrderByIdDesc(deptId);
    }

    @Override
    @Transactional(readOnly = true)
    public FeedbackForm getFeedbackForm(Long deptId, Long formId) {
        FeedbackForm form = formRepository.findById(formId)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback form not found"));
        verifyDepartmentOwnership(deptId, form.getAllocation().getSubject().getDepartment().getId());
        return form;
    }

    @Override
    public void createFeedbackForm(Long deptId, Long allocationId, String title, LocalDate openDate, LocalDate closeDate, boolean publishNow) {
        SubjectAllocation allocation = allocationRepository.findById(allocationId)
                .orElseThrow(() -> new ResourceNotFoundException("Subject allocation not found"));
        verifyDepartmentOwnership(deptId, allocation.getSubject().getDepartment().getId());

        if (closeDate.isBefore(openDate)) {
            throw new BusinessRuleException("Close date cannot be earlier than open date.");
        }

        FormStatus status = publishNow ? FormStatus.PUBLISHED : FormStatus.DRAFT;
        FeedbackForm form = new FeedbackForm(allocation, title.trim(), openDate, closeDate, status);
        formRepository.save(form);
    }

    @Override
    public void updateFormStatus(Long deptId, Long formId, FormStatus status) {
        FeedbackForm form = getFeedbackForm(deptId, formId);
        form.setStatus(status);
        formRepository.save(form);
    }

    @Override
    public void deleteFeedbackForm(Long deptId, Long formId) {
        FeedbackForm form = getFeedbackForm(deptId, formId);
        List<FeedbackResponse> existingResponses = responseRepository.findByFormIdOrderBySubmittedAtDesc(formId);
        if (!existingResponses.isEmpty()) {
            responseRepository.deleteAll(existingResponses);
        }
        formRepository.delete(form);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getFormSubmissionStatus(Long deptId, Long formId) {
        FeedbackForm form = getFeedbackForm(deptId, formId);
        SubjectAllocation alloc = form.getAllocation();

        List<Student> eligibleStudents = studentRepository.findByDepartmentIdAndSemesterAndSectionOrderByRollNoAsc(
                deptId, alloc.getSemester(), alloc.getSection());
        List<FeedbackResponse> responses = responseRepository.findByFormIdOrderBySubmittedAtDesc(formId);

        Set<Long> submittedStudentIds = responses.stream()
                .map(r -> r.getStudent().getId())
                .collect(Collectors.toSet());

        List<Student> pendingStudents = eligibleStudents.stream()
                .filter(s -> !submittedStudentIds.contains(s.getId()))
                .toList();

        Map<String, Object> data = new HashMap<>();
        data.put("form", form);
        data.put("responses", responses);
        data.put("pendingStudents", pendingStudents);
        data.put("totalEligible", eligibleStudents.size());
        data.put("submittedCount", responses.size());
        return data;
    }

    // Analytics
    @Override
    @Transactional(readOnly = true)
    public List<RatingStatDTO> getTeacherAnalytics(Long deptId) {
        return responseRepository.findTeacherRatings(deptId, null, null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RatingStatDTO> getSubjectAnalytics(Long deptId) {
        return responseRepository.findSubjectRatings(deptId, null, null, null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RatingStatDTO> getQuestionAnalytics(Long deptId) {
        return responseRepository.findQuestionRatings(deptId, null, null, null, null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RatingStatDTO> getStudentAnalytics(Long deptId) {
        return responseRepository.findStudentParticipationRatings(deptId);
    }
}