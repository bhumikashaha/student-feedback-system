package com.institute.feedback.service;

import com.institute.feedback.dto.FeedbackSubmissionDTO;
import com.institute.feedback.entity.*;
import java.util.List;

public interface StudentService {
    Student getLoggedInStudent(String username);
    List<SubjectAllocation> getCurrentSemesterSubjects(Student student);
    List<FeedbackForm> getPendingForms(Student student);
    List<FeedbackResponse> getSubmittedResponses(Student student);
    FeedbackForm validateAndGetFormForSubmission(Student student, Long formId);
    List<FeedbackQuestion> getActiveQuestions();
    void submitFeedback(Student student, FeedbackSubmissionDTO dto);
    FeedbackResponse getSubmittedResponseDetail(Student student, Long responseId);
}
