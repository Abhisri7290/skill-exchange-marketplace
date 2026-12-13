package com.skillexchange.dto;

public class RatingSummaryResponse {

    private Long targetId;
    private Double averageRating;
    private Long totalReviews;

    public RatingSummaryResponse(
            Long targetId,
            Double averageRating,
            Long totalReviews) {
        this.targetId = targetId;
        this.averageRating = averageRating;
        this.totalReviews = totalReviews;
    }

    public Long getTargetId() {
        return targetId;
    }

    public Double getAverageRating() {
        return averageRating;
    }

    public Long getTotalReviews() {
        return totalReviews;
    }

    public void setTargetId(Long targetId) {
        this.targetId = targetId;
    }

    public void setAverageRating(Double averageRating) {
        this.averageRating = averageRating;
    }

    public void setTotalReviews(Long totalReviews) {
        this.totalReviews = totalReviews;
    }
}
