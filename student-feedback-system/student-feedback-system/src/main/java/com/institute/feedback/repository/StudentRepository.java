package com.institute.feedback.repository;

import com.institute.feedback.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByUserUsername(String username);
    List<Student> findByDepartmentIdOrderBySemesterAscSectionAscRollNoAsc(Long departmentId);
    List<Student> findByDepartmentIdAndSemesterAndSectionOrderByRollNoAsc(Long departmentId, Integer semester, String section);
    boolean existsByRollNo(String rollNo);
    boolean existsByRollNoAndIdNot(String rollNo, Long id);
}
