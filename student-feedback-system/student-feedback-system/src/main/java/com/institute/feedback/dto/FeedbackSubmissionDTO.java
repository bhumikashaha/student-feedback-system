package com.institute.feedback.dto;

import java.util.HashMap;
import java.util.Map;

public class FeedbackSubmissionDTO {
    private Long formId;
    private Map<Long, Integer> ratings = new HashMap<>();
    private String comment;

    public Long getFormId() { return formId; }
    public void setFormId(Long formId) { this.formId = formId; }
    public Map<Long, Integer> getRatings() { return ratings; }
    public void setRatings(Map<Long, Integer> ratings) { this.ratings = ratings; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
}
