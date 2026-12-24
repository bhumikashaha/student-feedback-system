package com.institute.feedback.dto;

public class RatingStatDTO {
    private Long id;
    private String label;
    private String subLabel;
    private Double averageRating;
    private Long responseCount;

    public RatingStatDTO(Long id, String label, String subLabel, Double averageRating, Long responseCount) {
        this.id = id;
        this.label = label;
        this.subLabel = subLabel;
        this.averageRating = averageRating != null ? Math.round(averageRating * 100.0) / 100.0 : 0.0;
        this.responseCount = responseCount != null ? responseCount : 0L;
    }

    public RatingStatDTO(Long id, String label, Double averageRating, Long responseCount) {
        this(id, label, null, averageRating, responseCount);
    }

    public Long getId() { return id; }
    public String getLabel() { return label; }
    public String getSubLabel() { return subLabel; }
    public Double getAverageRating() { return averageRating; }
    public Long getResponseCount() { return responseCount; }
}
