package com.skillexchange.controller;

import com.skillexchange.entity.Booking;
import com.skillexchange.entity.User;
import com.skillexchange.repository.UserRepository;
import com.skillexchange.service.BookingService;
import com.skillexchange.entity.Role;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.skillexchange.entity.BookingStatus;
import com.skillexchange.repository.ReviewRepository;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

        private final BookingService bookingService;
        private final UserRepository userRepository;
        private final ReviewRepository reviewRepository;

        public BookingController(
                        BookingService bookingService,
                        UserRepository userRepository,
                        ReviewRepository reviewRepository) {

                this.bookingService = bookingService;
                this.userRepository = userRepository;
                this.reviewRepository = reviewRepository;
        }

        @PostMapping("/{serviceListingId}")
        public ResponseEntity<?> createBooking(
                        @PathVariable Long serviceListingId,
                        Authentication authentication) {

                try {
                        String customerEmail = authentication.getName();

                        Booking booking = bookingService.createBooking(
                                        customerEmail, serviceListingId);

                        return ResponseEntity.status(HttpStatus.CREATED)
                                        .body(Map.of(
                                                        "message", "Booking created successfully",
                                                        "bookingId", booking.getId(),
                                                        "serviceListingId",
                                                        booking.getServiceListing().getId(),
                                                        "status", booking.getStatus().name(),
                                                        "createdAt", booking.getCreatedAt()));

                } catch (IllegalArgumentException e) {
                        return ResponseEntity.badRequest()
                                        .body(Map.of("error", e.getMessage()));
                }
        }

        @GetMapping("/my-bookings")
        public ResponseEntity<?> getMyBookings(
                        Authentication authentication) {

                String customerEmail = authentication.getName();

                User customer = userRepository.findByEmail(customerEmail)
                                .orElseThrow(() -> new IllegalArgumentException("User not found"));

                List<Booking> bookings = bookingService.getCustomerBookings(customer.getId());

                List<Map<String, Object>> response = bookings.stream()
                                .map(booking -> Map.<String, Object>of(
                                                "bookingId", booking.getId(),
                                                "serviceListingId",
                                                booking.getServiceListing().getId(),
                                                "serviceTitle",
                                                booking.getServiceListing().getTitle(),
                                                "category",
                                                booking.getServiceListing().getCategory(),
                                                "price",
                                                booking.getServiceListing().getPrice(),
                                                "providerName",
                                                booking.getServiceListing().getProvider()
                                                                .getFullName(),
                                                "status", booking.getStatus().name(),
                                                "reviewed", reviewRepository.existsByBookingId(booking.getId()),
                                                "createdAt", booking.getCreatedAt()))
                                .toList();

                return ResponseEntity.ok(response);
        }

        @GetMapping("/provider-bookings")
        public ResponseEntity<?> getProviderBookings(Authentication authentication) {
                try {
                        String providerEmail = authentication.getName();

                        User provider = userRepository.findByEmail(providerEmail)
                                        .orElseThrow(() -> new IllegalArgumentException("Provider not found"));

                        if (provider.getRole() != Role.PROVIDER) {
                                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                                                .body(Map.of("error",
                                                                "Only providers can view incoming bookings"));
                        }

                        List<Booking> bookings = bookingService.getProviderBookings(provider.getId());

                        List<Map<String, Object>> response = bookings.stream()
                                        .map(booking -> Map.<String, Object>of(
                                                        "bookingId", booking.getId(),
                                                        "serviceListingId", booking.getServiceListing().getId(),
                                                        "serviceTitle", booking.getServiceListing().getTitle(),
                                                        "category", booking.getServiceListing().getCategory(),
                                                        "price", booking.getServiceListing().getPrice(),
                                                        "customerName", booking.getCustomer().getFullName(),
                                                        "status", booking.getStatus().name(),
                                                        "createdAt", booking.getCreatedAt()))
                                        .toList();
                        return ResponseEntity.ok(response);

                } catch (IllegalArgumentException e) {
                        return ResponseEntity.badRequest()
                                        .body(Map.of("error", e.getMessage()));
                }
        }

        @PatchMapping("/{bookingId}/accept")
        public ResponseEntity<?> acceptBooking(
                        @PathVariable Long bookingId,
                        Authentication authentication) {
                return updateBooking(bookingId, authentication, BookingStatus.ACCEPTED);
        }

        @PatchMapping("/{bookingId}/reject")
        public ResponseEntity<?> rejectBooking(
                        @PathVariable Long bookingId,
                        Authentication authentication) {
                return updateBooking(bookingId, authentication, BookingStatus.REJECTED);
        }

        private ResponseEntity<?> updateBooking(
                        Long bookingId,
                        Authentication authentication,
                        BookingStatus status) {
                try {
                        String providerEmail = authentication.getName();

                        User provider = userRepository.findByEmail(providerEmail)
                                        .orElseThrow(() -> new IllegalArgumentException("Provider not found"));

                        Booking booking = bookingService.updateBookingStatus(
                                        provider.getId(), bookingId, status);

                        return ResponseEntity.ok(Map.of(
                                        "message", "Booking " + status.name().toLowerCase()
                                                        + " successfully",
                                        "bookingId", booking.getId(),
                                        "status", booking.getStatus().name()));

                } catch (IllegalArgumentException e) {
                        return ResponseEntity.badRequest()
                                        .body(Map.of("error", e.getMessage()));
                }
        }

        @PatchMapping("/{bookingId}/cancel")
        public ResponseEntity<?> cancelBooking(
                        @PathVariable Long bookingId,
                        Authentication authentication) {

                try {
                        String customerEmail = authentication.getName();

                        User customer = userRepository.findByEmail(customerEmail)
                                        .orElseThrow(() -> new IllegalArgumentException("Customer not found"));

                        Booking booking = bookingService.cancelBooking(
                                        customer.getId(), bookingId);

                        return ResponseEntity.ok(Map.of(
                                        "message", "Booking cancelled successfully",
                                        "bookingId", booking.getId(),
                                        "status", booking.getStatus().name()));

                } catch (IllegalArgumentException e) {
                        return ResponseEntity.badRequest()
                                        .body(Map.of("error", e.getMessage()));
                }
        }

        @PatchMapping("/{bookingId}/complete")
        public ResponseEntity<?> completeBooking(
                        @PathVariable Long bookingId,
                        Authentication authentication) {

                try {
                        String providerEmail = authentication.getName();

                        User provider = userRepository.findByEmail(providerEmail)
                                        .orElseThrow(() -> new IllegalArgumentException("Provider not found"));

                        Booking booking = bookingService.completeBooking(
                                        provider.getId(), bookingId);

                        return ResponseEntity.ok(Map.of(
                                        "message", "Booking completed successfully",
                                        "bookingId", booking.getId(),
                                        "status", booking.getStatus().name()));

                } catch (IllegalArgumentException e) {
                        return ResponseEntity.badRequest()
                                        .body(Map.of("error", e.getMessage()));
                }
        }

}
