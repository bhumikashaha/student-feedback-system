package com.institute.feedback.service;

import com.institute.feedback.dto.RatingStatDTO;
import com.institute.feedback.entity.Department;
import com.institute.feedback.entity.Subject;
import com.institute.feedback.entity.Teacher;
import com.institute.feedback.entity.User;

import java.util.List;

public interface PrincipalService {
    Double getOverallInstituteAverage(String academicYear, Integer semester);
    List<RatingStatDTO> getDepartmentWiseRatings(String academicYear, Integer semester);
    List<RatingStatDTO> getTopPerformingTeachers(String academicYear, Integer semester, int limit);
    List<RatingStatDTO> getLowestPerformingTeachers(String academicYear, Integer semester, int limit);
    Department getDepartmentById(Long deptId);
    List<RatingStatDTO> getDepartmentTeachers(Long deptId, String academicYear, Integer semester);
    Teacher getTeacherById(Long teacherId);
    List<RatingStatDTO> getTeacherSubjects(Long deptId, Long teacherId, String academicYear, Integer semester);
    Subject getSubjectById(Long subjectId);
    List<RatingStatDTO> getQuestionBreakdown(Long deptId, Long teacherId, Long subjectId, String academicYear, Integer semester);
    List<String> getAcademicYears();
    List<Integer> getSemesters();
    List<Department> getAllDepartments();
    Department createDepartment(String name);
    List<Subject> getAllSubjects();
    Subject createSubject(Long departmentId, String name, String code, Integer semester);
    User createHod(String username, String rawPassword, String fullName, String email, Long departmentId);
    List<User> getHodUsers();
}
