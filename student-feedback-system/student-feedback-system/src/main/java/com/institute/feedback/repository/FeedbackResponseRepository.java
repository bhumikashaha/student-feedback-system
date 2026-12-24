package com.institute.feedback.repository;

import com.institute.feedback.dto.RatingStatDTO;
import com.institute.feedback.entity.FeedbackResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface FeedbackResponseRepository extends JpaRepository<FeedbackResponse, Long> {
    boolean existsByFormIdAndStudentId(Long formId, Long studentId);

    Optional<FeedbackResponse> findByFormIdAndStudentId(Long formId, Long studentId);

    List<FeedbackResponse> findByStudentIdOrderBySubmittedAtDesc(Long studentId);

    List<FeedbackResponse> findByFormIdOrderBySubmittedAtDesc(Long formId);

    @Query("SELECT r.form.id FROM FeedbackResponse r WHERE r.student.id = :studentId")
    List<Long> findSubmittedFormIdsByStudentId(@Param("studentId") Long studentId);

    @Query("SELECT AVG(a.rating) FROM FeedbackAnswer a " +
           "JOIN a.response r JOIN r.form f JOIN f.allocation al " +
           "WHERE (:academicYear IS NULL OR :academicYear = '' OR al.academicYear = :academicYear) " +
           "AND (:semester IS NULL OR al.semester = :semester)")
    Double findOverallAverageRating(@Param("academicYear") String academicYear,
                                    @Param("semester") Integer semester);

    @Query("SELECT new com.institute.feedback.dto.RatingStatDTO(" +
           "d.id, d.name, AVG(a.rating), COUNT(DISTINCT r.id)) " +
           "FROM Department d " +
           "LEFT JOIN Subject s ON s.department.id = d.id " +
           "LEFT JOIN SubjectAllocation al ON al.subject.id = s.id " +
           "AND (:academicYear IS NULL OR :academicYear = '' OR al.academicYear = :academicYear) " +
           "AND (:semester IS NULL OR al.semester = :semester) " +
           "LEFT JOIN FeedbackForm f ON f.allocation.id = al.id " +
           "LEFT JOIN FeedbackResponse r ON r.form.id = f.id " +
           "LEFT JOIN FeedbackAnswer a ON a.response.id = r.id " +
           "GROUP BY d.id, d.name ORDER BY d.name ASC")
    List<RatingStatDTO> findDepartmentWiseRatings(@Param("academicYear") String academicYear,
                                                  @Param("semester") Integer semester);

    @Query("SELECT new com.institute.feedback.dto.RatingStatDTO(" +
           "t.id, t.name, d.name, AVG(a.rating), COUNT(DISTINCT r.id)) " +
           "FROM FeedbackAnswer a " +
           "JOIN a.response r JOIN r.form f JOIN f.allocation al " +
           "JOIN al.teacher t JOIN t.department d " +
           "WHERE (:deptId IS NULL OR d.id = :deptId) " +
           "AND (:academicYear IS NULL OR :academicYear = '' OR al.academicYear = :academicYear) " +
           "AND (:semester IS NULL OR al.semester = :semester) " +
           "GROUP BY t.id, t.name, d.name " +
           "ORDER BY AVG(a.rating) DESC")
    List<RatingStatDTO> findTeacherRatings(@Param("deptId") Long deptId,
                                           @Param("academicYear") String academicYear,
                                           @Param("semester") Integer semester);

    @Query("SELECT new com.institute.feedback.dto.RatingStatDTO(" +
           "s.id, s.name, CONCAT(s.code, ' (Sem ', al.semester, '-', al.section, ')'), AVG(a.rating), COUNT(DISTINCT r.id)) " +
           "FROM FeedbackAnswer a " +
           "JOIN a.response r JOIN r.form f JOIN f.allocation al JOIN al.subject s " +
           "WHERE s.department.id = :deptId " +
           "AND (:teacherId IS NULL OR al.teacher.id = :teacherId) " +
           "AND (:academicYear IS NULL OR :academicYear = '' OR al.academicYear = :academicYear) " +
           "AND (:semester IS NULL OR al.semester = :semester) " +
           "GROUP BY s.id, s.name, s.code, al.semester, al.section " +
           "ORDER BY AVG(a.rating) DESC")
    List<RatingStatDTO> findSubjectRatings(@Param("deptId") Long deptId,
                                           @Param("teacherId") Long teacherId,
                                           @Param("academicYear") String academicYear,
                                           @Param("semester") Integer semester);

    @Query("SELECT new com.institute.feedback.dto.RatingStatDTO(" +
           "q.id, q.questionText, AVG(a.rating), COUNT(a.id)) " +
           "FROM FeedbackAnswer a " +
           "JOIN a.question q JOIN a.response r JOIN r.form f JOIN f.allocation al " +
           "WHERE al.subject.department.id = :deptId " +
           "AND (:teacherId IS NULL OR al.teacher.id = :teacherId) " +
           "AND (:subjectId IS NULL OR al.subject.id = :subjectId) " +
           "AND (:academicYear IS NULL OR :academicYear = '' OR al.academicYear = :academicYear) " +
           "AND (:semester IS NULL OR al.semester = :semester) " +
           "GROUP BY q.id, q.questionText " +
           "ORDER BY q.id ASC")
    List<RatingStatDTO> findQuestionRatings(@Param("deptId") Long deptId,
                                            @Param("teacherId") Long teacherId,
                                            @Param("subjectId") Long subjectId,
                                            @Param("academicYear") String academicYear,
                                            @Param("semester") Integer semester);

    @Query("SELECT new com.institute.feedback.dto.RatingStatDTO(" +
           "st.id, u.fullName, st.rollNo, AVG(a.rating), COUNT(DISTINCT r.id)) " +
           "FROM FeedbackAnswer a " +
           "JOIN a.response r JOIN r.student st JOIN st.user u " +
           "WHERE st.department.id = :deptId " +
           "GROUP BY st.id, u.fullName, st.rollNo " +
           "ORDER BY st.rollNo ASC")
    List<RatingStatDTO> findStudentParticipationRatings(@Param("deptId") Long deptId);

    @Query("SELECT DISTINCT r FROM FeedbackResponse r " +
            "JOIN FETCH r.student st " +
            "LEFT JOIN FETCH st.user u " +
            "JOIN FETCH r.form f " +
            "JOIN FETCH f.allocation sa " +
            "JOIN FETCH sa.subject sub " +
            "JOIN FETCH sa.teacher t " +
            "LEFT JOIN FETCH sub.department d " +
            "LEFT JOIN FETCH r.answers a " +
            "LEFT JOIN FETCH a.question q " +
            "WHERE (:academicYear IS NULL OR :academicYear = '' OR sa.academicYear = :academicYear) " +
            "AND (:semester IS NULL OR sa.semester = :semester) " +
            "ORDER BY d.name, sa.semester, st.rollNo, f.title")
    List<FeedbackResponse> findDetailedResponsesForPrincipal(@Param("academicYear") String academicYear,
                                                             @Param("semester") Integer semester);

    @Query("SELECT DISTINCT r FROM FeedbackResponse r " +
            "JOIN FETCH r.student st " +
            "LEFT JOIN FETCH st.user u " +
            "JOIN FETCH r.form f " +
            "JOIN FETCH f.allocation sa " +
            "JOIN FETCH sa.subject sub " +
            "JOIN FETCH sa.teacher t " +
            "LEFT JOIN FETCH r.answers a " +
            "LEFT JOIN FETCH a.question q " +
            "WHERE sub.department.id = :deptId " +
            "ORDER BY sa.semester, sa.section, st.rollNo, f.title")
    List<FeedbackResponse> findDetailedResponsesByDepartment(@Param("deptId") Long deptId);
}
