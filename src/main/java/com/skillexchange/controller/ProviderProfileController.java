package com.skillexchange.controller;

import com.skillexchange.dto.ProviderProfileResponse;
import com.skillexchange.dto.ReviewResponse;
import com.skillexchange.entity.Review;
import com.skillexchange.entity.ServiceListing;
import com.skillexchange.service.ProviderProfileService;
import com.skillexchange.service.ReviewService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/providers")
public class ProviderProfileController {

    private final ProviderProfileService providerProfileService;
    private final ReviewService reviewService;

    public ProviderProfileController(
            ProviderProfileService providerProfileService,
            ReviewService reviewService) {
        this.providerProfileService = providerProfileService;
        this.reviewService = reviewService;
    }

    @GetMapping("/{providerId}")
    public ResponseEntity<?> getProviderProfile(
            @PathVariable Long providerId) {

        try {
            ProviderProfileResponse profile =
                    providerProfileService.getProviderProfile(providerId);

            return ResponseEntity.ok(profile);

        } catch (IllegalArgumentException exception) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", exception.getMessage()));
        }
    }

    @GetMapping("/{providerId}/services")
    public ResponseEntity<?> getProviderServices(
            @PathVariable Long providerId) {

        try {
            List<ServiceListing> services =
                    providerProfileService.getProviderServices(providerId);

            List<Map<String, Object>> response = services.stream()
                    .map(service -> {
                        Map<String, Object> item = new java.util.LinkedHashMap<>();
                        item.put("id", service.getId());
                        item.put("title", service.getTitle());
                        item.put("description", service.getDescription());
                        item.put("category", service.getCategory());
                        item.put("price", service.getPrice());
                        item.put("active", service.isActive());
                        item.put("providerId", service.getProvider().getId());
                        return item;
                    })
                    .toList();

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException exception) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", exception.getMessage()));
        }
    }

    @GetMapping("/{providerId}/reviews")
    public ResponseEntity<?> getProviderReviews(
        @PathVariable Long providerId) {

    try {
        // Validate that this ID belongs to a provider
        providerProfileService.getProviderProfile(providerId);

        List<ReviewResponse> reviews =
                reviewService.getReviewsForProvider(providerId);

        return ResponseEntity.ok(reviews);

    } catch (IllegalArgumentException e) {
        return ResponseEntity.badRequest()
                .body(java.util.Map.of("error", e.getMessage()));
    }
}
}