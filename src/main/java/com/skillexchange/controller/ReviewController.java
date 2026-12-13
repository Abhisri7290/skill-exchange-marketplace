
package com.skillexchange.controller;

import com.skillexchange.dto.RatingSummaryResponse;
import com.skillexchange.dto.ReviewRequest;
import com.skillexchange.entity.Review;
import com.skillexchange.entity.User;
import com.skillexchange.repository.UserRepository;
import com.skillexchange.service.ReviewService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.skillexchange.dto.ReviewResponse;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;
    private final UserRepository userRepository;

    public ReviewController(
            ReviewService reviewService,
            UserRepository userRepository) {
        this.reviewService = reviewService;
        this.userRepository = userRepository;
    }

    @PostMapping("/{bookingId}")
    public ResponseEntity<?> createReview(
            @PathVariable Long bookingId,
            @RequestBody ReviewRequest request,
            Authentication authentication) {
        try {
            User customer = getAuthenticatedUser(authentication);

            Review review = reviewService.createReview(
                    customer.getId(),
                    bookingId,
                    request.getRating(),
                    request.getComment());

            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "message", "Review submitted successfully",
                    "reviewId", review.getId(),
                    "bookingId", bookingId,
                    "rating", review.getRating(),
                    "comment", review.getComment() == null
                            ? "" : review.getComment(),
                    "createdAt", review.getCreatedAt().toString()
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", e.getMessage()));
        }
    }

@GetMapping("/service/{serviceListingId}")
public ResponseEntity<List<ReviewResponse>> getServiceReviews(
        @PathVariable Long serviceListingId) {

    return ResponseEntity.ok(
            reviewService.getReviewsForService(serviceListingId));
}

@GetMapping("/provider/{providerId}")
public ResponseEntity<List<ReviewResponse>> getProviderReviews(
        @PathVariable Long providerId) {

    return ResponseEntity.ok(
            reviewService.getReviewsForProvider(providerId));
}

    @GetMapping("/provider/{providerId}/summary")
    public ResponseEntity<RatingSummaryResponse> getProviderRatingSummary(
            @PathVariable Long providerId) {

        return ResponseEntity.ok(
                reviewService.getProviderRatingSummary(providerId));
    }

    @GetMapping("/service/{serviceListingId}/summary")
    public ResponseEntity<RatingSummaryResponse> getServiceRatingSummary(
            @PathVariable Long serviceListingId) {

        return ResponseEntity.ok(
                reviewService.getServiceRatingSummary(serviceListingId));
    }

    private User getAuthenticatedUser(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new IllegalArgumentException(
                    "Authentication is required");
        }

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));
    }
}
