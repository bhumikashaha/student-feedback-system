package com.institute.feedback.service;

import com.institute.feedback.dto.RatingStatDTO;
import com.institute.feedback.dto.StudentFormDTO;
import com.institute.feedback.entity.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface HodService {
    Department getHodDepartment(Long deptId);

    // Teachers
    List<Teacher> getTeachers(Long deptId);
    Teacher getTeacher(Long deptId, Long teacherId);
    void saveTeacher(Long deptId, Teacher teacher);
    void deleteTeacher(Long deptId, Long teacherId);

    // Subjects
    List<Subject> getSubjects(Long deptId);
    Subject getSubject(Long deptId, Long subjectId);
    void saveSubject(Long deptId, Subject subject);
    void deleteSubject(Long deptId, Long subjectId);

    // Students
    List<Student> getStudents(Long deptId);
    StudentFormDTO getStudentForm(Long deptId, Long studentId);
    void saveStudent(Long deptId, StudentFormDTO dto);
    void deleteStudent(Long deptId, Long studentId);

    // Allocations
    List<SubjectAllocation> getAllocations(Long deptId);
    void createAllocation(Long deptId, Long subjectId, Long teacherId, String academicYear, Integer semester, String section);
    void deleteAllocation(Long deptId, Long allocationId);

    // Feedback Forms
    List<FeedbackForm> getFeedbackForms(Long deptId);
    FeedbackForm getFeedbackForm(Long deptId, Long formId);
    void createFeedbackForm(Long deptId, Long allocationId, String title, LocalDate openDate, LocalDate closeDate, boolean publishNow);
    void updateFormStatus(Long deptId, Long formId, FormStatus status);
    void deleteFeedbackForm(Long deptId, Long formId);
    Map<String, Object> getFormSubmissionStatus(Long deptId, Long formId);

    // Analytics
    List<RatingStatDTO> getTeacherAnalytics(Long deptId);
    List<RatingStatDTO> getSubjectAnalytics(Long deptId);
    List<RatingStatDTO> getQuestionAnalytics(Long deptId);
    List<RatingStatDTO> getStudentAnalytics(Long deptId);
}