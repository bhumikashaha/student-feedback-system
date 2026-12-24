package com.institute.feedback.repository;

import com.institute.feedback.entity.FeedbackForm;
import com.institute.feedback.entity.FormStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface FeedbackFormRepository extends JpaRepository<FeedbackForm, Long> {
    List<FeedbackForm> findByAllocationSubjectDepartmentIdOrderByIdDesc(Long departmentId);

    @Query("SELECT f FROM FeedbackForm f WHERE f.allocation.subject.department.id = :deptId " +
           "AND f.allocation.semester = :semester AND f.allocation.section = :section " +
           "AND f.status = :status ORDER BY f.closeDate ASC")
    List<FeedbackForm> findPublishedFormsForStudent(@Param("deptId") Long deptId,
                                                    @Param("semester") Integer semester,
                                                    @Param("section") String section,
                                                    @Param("status") FormStatus status);
}
