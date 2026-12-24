package com.institute.feedback.repository;

import com.institute.feedback.entity.FeedbackQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FeedbackQuestionRepository extends JpaRepository<FeedbackQuestion, Long> {
    List<FeedbackQuestion> findByActiveTrueOrderByIdAsc();
}
