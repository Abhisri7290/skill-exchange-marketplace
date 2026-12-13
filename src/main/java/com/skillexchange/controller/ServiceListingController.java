package com.skillexchange.controller;

import com.skillexchange.dto.CreateServiceListingRequest;
import com.skillexchange.entity.ServiceListing;
import com.skillexchange.service.ServiceListingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.skillexchange.dto.UpdateServiceListingRequest;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.skillexchange.service.ReviewService;

@RestController
@RequestMapping("/api/services")
public class ServiceListingController {

        private final ServiceListingService serviceListingService;
        private final ReviewService reviewService;

        public ServiceListingController(
                        ServiceListingService serviceListingService,
                        ReviewService reviewService) {
                this.serviceListingService = serviceListingService;
                this.reviewService = reviewService;
        }

        @PostMapping
        public ResponseEntity<?> createListing(
                        Authentication authentication,
                        @Valid @RequestBody CreateServiceListingRequest request) {

                try {
                        ServiceListing listing = serviceListingService.createListing(
                                        authentication.getName(), request);

                        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                                        "message", "Service listing created successfully",
                                        "id", listing.getId(),
                                        "title", listing.getTitle(),
                                        "description", listing.getDescription(),
                                        "category", listing.getCategory(),
                                        "price", listing.getPrice(),
                                        "active", listing.isActive(),
                                        "providerId", listing.getProvider().getId()));

                } catch (IllegalArgumentException e) {
                        if ("Only providers can create service listings"
                                        .equals(e.getMessage())) {
                                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                                                .body(Map.of("error", e.getMessage()));
                        }

                        return ResponseEntity.badRequest()
                                        .body(Map.of("error", e.getMessage()));
                }
        }

        @GetMapping
        public ResponseEntity<Map<String, Object>> getActiveListings(

                        @RequestParam(required = false) String keyword,
                        @RequestParam(required = false) String category,
                        @RequestParam(required = false) String sort,
                        @RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "10") int size) {

                if (sort != null
                        && !sort.isBlank()
                        && !sort.equalsIgnoreCase("priceAsc")
                        && !sort.equalsIgnoreCase("priceDesc")
                        && !sort.equalsIgnoreCase("ratingAsc")
                        && !sort.equalsIgnoreCase("ratingDesc")) {
                return ResponseEntity.badRequest().build();
                }

                List<ServiceListing> results = serviceListingService.searchAndSortActiveListings(
                                keyword, category, sort);

                if (page < 0 || size < 1 || size > 100) {
                        return ResponseEntity.badRequest().build();
                }

                long totalElements = results.size();

                int totalPages = (int) Math.ceil((double) totalElements / size);

                long start = (long) page * size;

                List<Map<String, Object>> listings = results.stream()
                                .skip(start)
                                .limit(size)
                                .map(this::buildListingResponse)
                                .toList();

                Map<String, Object> response = Map.of(
                                "content", listings,
                                "currentPage", page,
                                "pageSize", size,
                                "totalElements", totalElements,
                                "totalPages", totalPages,
                                "hasNext", page < totalPages - 1,
                                "hasPrevious", page > 0 && page < totalPages);

                return ResponseEntity.ok(response);
        }

        @GetMapping("/my-listings")
        public ResponseEntity<?> getMyListings(
                        Authentication authentication) {

                try {
                        List<ServiceListing> listings = serviceListingService.getProviderListings(
                                        authentication.getName());

                        List<Map<String, Object>> response = listings.stream()
                                        .map(this::buildListingResponse)
                                        .toList();

                        return ResponseEntity.ok(response);

                } catch (IllegalArgumentException e) {
                        if ("Only providers can view their service listings"
                                        .equals(e.getMessage())) {
                                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                                                .body(Map.of("error", e.getMessage()));
                        }

                        return ResponseEntity.badRequest()
                                        .body(Map.of("error", e.getMessage()));
                }
        }

        @PutMapping("/{listingId}")
        public ResponseEntity<?> updateListing(
                        Authentication authentication,
                        @PathVariable Long listingId,
                        @Valid @RequestBody UpdateServiceListingRequest request) {
                try {
                        ServiceListing listing = serviceListingService.updateListing(
                                        authentication.getName(), listingId, request);

                        return ResponseEntity.ok(Map.of(
                                        "message", "Service listing updated successfully",
                                        "id", listing.getId(),
                                        "title", listing.getTitle(),
                                        "description", listing.getDescription(),
                                        "category", listing.getCategory(),
                                        "price", listing.getPrice(),
                                        "active", listing.isActive(),
                                        "providerId", listing.getProvider().getId()));
                } catch (IllegalArgumentException e) {
                        if (e.getMessage().startsWith("Only providers")
                                        || e.getMessage().startsWith("You can only")) {
                                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                                                .body(Map.of("error", e.getMessage()));
                        }

                        return ResponseEntity.badRequest()
                                        .body(Map.of("error", e.getMessage()));
                }
        }

        @PatchMapping("/{listingId}/deactivate")
        public ResponseEntity<?> deactivateListing(
                        Authentication authentication,
                        @PathVariable Long listingId) {

                try {
                        ServiceListing listing = serviceListingService.deactivateListing(
                                        authentication.getName(), listingId);

                        return ResponseEntity.ok(Map.of(
                                        "message", "Service listing deactivated successfully",
                                        "id", listing.getId(),
                                        "title", listing.getTitle(),
                                        "active", listing.isActive()));

                } catch (IllegalArgumentException e) {

                        if (e.getMessage().startsWith("Only providers")
                                        || e.getMessage().startsWith("You can only")) {
                                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                                                .body(Map.of("error", e.getMessage()));
                        }

                        return ResponseEntity.badRequest()
                                        .body(Map.of("error", e.getMessage()));
                }
        }

        @GetMapping("/sort/price-asc")
        public ResponseEntity<?> getServicesByPriceAscending() {
                return ResponseEntity.ok(
                                serviceListingService.getActiveListingsByPriceAsc()
                                                .stream()
                                                .map(this::buildListingResponse)
                                                .toList());
        }

        @PatchMapping("/{listingId}/reactivate")
        public ResponseEntity<?> reactivateListing(
                        @PathVariable Long listingId,
                        Authentication authentication) {

                ServiceListing listing = serviceListingService.reactivateListing(
                                authentication.getName(), listingId);

                return ResponseEntity.ok(
                                "Service listing reactivated successfully");
        }

        @GetMapping("/sort/price-desc")
        public ResponseEntity<?> getServicesByPriceDescending() {
                return ResponseEntity.ok(
                                serviceListingService.getActiveListingsByPriceDesc()
                                                .stream()
                                                .map(this::buildListingResponse)
                                                .toList());
        }

        private Map<String, Object> buildListingResponse(
                        ServiceListing listing) {

                Map<String, Object> response = new HashMap<>();

                response.put("id", listing.getId());
                response.put("title", listing.getTitle());
                response.put("description", listing.getDescription());
                response.put("category", listing.getCategory());
                response.put("price", listing.getPrice());
                response.put("active", listing.isActive());
                response.put("providerId", listing.getProvider().getId());

                var ratingSummary = reviewService.getServiceRatingSummary(listing.getId());

                response.put("averageRating", ratingSummary.getAverageRating());
                response.put("totalReviews", ratingSummary.getTotalReviews());

                return response;
        }
}
