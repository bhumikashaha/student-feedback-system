package com.institute.feedback.repository;

import com.institute.feedback.entity.SubjectAllocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface SubjectAllocationRepository extends JpaRepository<SubjectAllocation, Long> {
    List<SubjectAllocation> findBySubjectDepartmentIdOrderByAcademicYearDescSemesterAscSectionAsc(Long departmentId);

    List<SubjectAllocation> findBySubjectDepartmentIdAndSemesterAndSection(Long departmentId, Integer semester, String section);

    boolean existsBySubjectIdAndAcademicYearAndSemesterAndSection(Long subjectId, String academicYear, Integer semester, String section);

    @Query("SELECT DISTINCT sa.academicYear FROM SubjectAllocation sa ORDER BY sa.academicYear DESC")
    List<String> findDistinctAcademicYears();

    @Query("SELECT DISTINCT sa.semester FROM SubjectAllocation sa ORDER BY sa.semester ASC")
    List<Integer> findDistinctSemesters();
}
