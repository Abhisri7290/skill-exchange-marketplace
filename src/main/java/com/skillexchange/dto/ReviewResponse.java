package com.skillexchange.dto;

import java.time.LocalDateTime;

public record ReviewResponse(
        Long reviewId,
        Integer rating,
        String comment,
        LocalDateTime createdAt,
        Long bookingId,
        Long serviceListingId,
        String customerName
) {
}
