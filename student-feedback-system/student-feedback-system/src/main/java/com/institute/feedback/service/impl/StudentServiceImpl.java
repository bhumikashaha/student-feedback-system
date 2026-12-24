package com.institute.feedback.service.impl;

import com.institute.feedback.dto.FeedbackSubmissionDTO;
import com.institute.feedback.entity.*;
import com.institute.feedback.exception.AccessDeniedDepartmentException;
import com.institute.feedback.exception.BusinessRuleException;
import com.institute.feedback.exception.ResourceNotFoundException;
import com.institute.feedback.repository.*;
import com.institute.feedback.service.StudentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final SubjectAllocationRepository allocationRepository;
    private final FeedbackFormRepository formRepository;
    private final FeedbackQuestionRepository questionRepository;
    private final FeedbackResponseRepository responseRepository;

    public StudentServiceImpl(StudentRepository studentRepository,
                              SubjectAllocationRepository allocationRepository,
                              FeedbackFormRepository formRepository,
                              FeedbackQuestionRepository questionRepository,
                              FeedbackResponseRepository responseRepository) {
        this.studentRepository = studentRepository;
        this.allocationRepository = allocationRepository;
        this.formRepository = formRepository;
        this.questionRepository = questionRepository;
        this.responseRepository = responseRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Student getLoggedInStudent(String username) {
        return studentRepository.findByUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for user: " + username));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubjectAllocation> getCurrentSemesterSubjects(Student student) {
        return allocationRepository.findBySubjectDepartmentIdAndSemesterAndSection(
                student.getDepartment().getId(),
                student.getSemester(),
                student.getSection()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<FeedbackForm> getPendingForms(Student student) {
        List<FeedbackForm> published = formRepository.findPublishedFormsForStudent(
                student.getDepartment().getId(),
                student.getSemester(),
                student.getSection(),
                FormStatus.PUBLISHED
        );
        Set<Long> submittedIds = new HashSet<>(responseRepository.findSubmittedFormIdsByStudentId(student.getId()));
        LocalDate today = LocalDate.now();

        return published.stream()
                .filter(f -> !submittedIds.contains(f.getId()))
                .filter(f -> !today.isBefore(f.getOpenDate()) && !today.isAfter(f.getCloseDate()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<FeedbackResponse> getSubmittedResponses(Student student) {
        return responseRepository.findByStudentIdOrderBySubmittedAtDesc(student.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public FeedbackForm validateAndGetFormForSubmission(Student student, Long formId) {
        FeedbackForm form = formRepository.findById(formId)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback form not found"));

        SubjectAllocation alloc = form.getAllocation();
        if (!alloc.getSubject().getDepartment().getId().equals(student.getDepartment().getId())
                || !alloc.getSemester().equals(student.getSemester())
                || !alloc.getSection().equalsIgnoreCase(student.getSection())) {
            throw new AccessDeniedDepartmentException("You are not authorized to access this feedback form.");
        }

        if (form.getStatus() != FormStatus.PUBLISHED) {
            throw new BusinessRuleException("This feedback form is not currently open for submissions.");
        }

        LocalDate today = LocalDate.now();
        if (today.isBefore(form.getOpenDate()) || today.isAfter(form.getCloseDate())) {
            throw new BusinessRuleException("This feedback form is outside its scheduled open/close dates.");
        }

        if (responseRepository.existsByFormIdAndStudentId(formId, student.getId())) {
            throw new BusinessRuleException("You have already submitted feedback for this subject.");
        }

        return form;
    }

    @Override
    @Transactional(readOnly = true)
    public List<FeedbackQuestion> getActiveQuestions() {
        return questionRepository.findByActiveTrueOrderByIdAsc();
    }

    @Override
    public void submitFeedback(Student student, FeedbackSubmissionDTO dto) {
        FeedbackForm form = validateAndGetFormForSubmission(student, dto.getFormId());
        List<FeedbackQuestion> questions = getActiveQuestions();

        if (dto.getRatings() == null || dto.getRatings().size() < questions.size()) {
            throw new BusinessRuleException("Please provide a rating (1-5) for every question.");
        }

        FeedbackResponse response = new FeedbackResponse(
                form,
                student,
                dto.getComment() != null ? dto.getComment().trim() : "",
                LocalDateTime.now()
        );

        for (FeedbackQuestion question : questions) {
            Integer rating = dto.getRatings().get(question.getId());
            if (rating == null || rating < 1 || rating > 5) {
                throw new BusinessRuleException("Invalid rating value for question: " + question.getQuestionText());
            }
            response.addAnswer(new FeedbackAnswer(question, rating));
        }

        responseRepository.save(response);
    }

    @Override
    @Transactional(readOnly = true)
    public FeedbackResponse getSubmittedResponseDetail(Student student, Long responseId) {
        FeedbackResponse response = responseRepository.findById(responseId)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback response not found"));
        if (!response.getStudent().getId().equals(student.getId())) {
            throw new AccessDeniedDepartmentException("You can only view your own submitted feedback.");
        }
        return response;
    }
}
