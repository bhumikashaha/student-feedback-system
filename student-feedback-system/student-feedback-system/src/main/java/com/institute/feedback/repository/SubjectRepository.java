package com.institute.feedback.repository;

import com.institute.feedback.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SubjectRepository extends JpaRepository<Subject, Long> {
    List<Subject> findByDepartmentIdOrderBySemesterAscCodeAsc(Long departmentId);
    boolean existsByCode(String code);
    boolean existsByCodeAndIdNot(String code, Long id);
}
