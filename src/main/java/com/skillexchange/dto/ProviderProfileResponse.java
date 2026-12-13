package com.skillexchange.dto;

public class ProviderProfileResponse {

    private Long providerId;
    private String providerName;
    private Double averageRating;
    private Long totalReviews;
    private Long totalActiveServices;

    public ProviderProfileResponse() {
    }

    public ProviderProfileResponse(
            Long providerId,
            String providerName,
            Double averageRating,
            Long totalReviews,
            Long totalActiveServices) {
        this.providerId = providerId;
        this.providerName = providerName;
        this.averageRating = averageRating;
        this.totalReviews = totalReviews;
        this.totalActiveServices = totalActiveServices;
    }

    public Long getProviderId() {
        return providerId;
    }

    public void setProviderId(Long providerId) {
        this.providerId = providerId;
    }

    public String getProviderName() {
        return providerName;
    }

    public void setProviderName(String providerName) {
        this.providerName = providerName;
    }

    public Double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(Double averageRating) {
        this.averageRating = averageRating;
    }

    public Long getTotalReviews() {
        return totalReviews;
    }

    public void setTotalReviews(Long totalReviews) {
        this.totalReviews = totalReviews;
    }

    public Long getTotalActiveServices() {
        return totalActiveServices;
    }

    public void setTotalActiveServices(Long totalActiveServices) {
        this.totalActiveServices = totalActiveServices;
    }
}
