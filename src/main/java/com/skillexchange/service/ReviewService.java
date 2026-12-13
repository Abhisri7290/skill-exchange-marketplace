package com.skillexchange.service;

import com.skillexchange.dto.RatingSummaryResponse;
import com.skillexchange.dto.ReviewResponse;
import com.skillexchange.entity.Booking;
import com.skillexchange.entity.BookingStatus;
import com.skillexchange.entity.Review;
import com.skillexchange.entity.User;
import com.skillexchange.repository.BookingRepository;
import com.skillexchange.repository.ReviewRepository;
import com.skillexchange.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;

    public ReviewService(
            ReviewRepository reviewRepository,
            BookingRepository bookingRepository,
            UserRepository userRepository) {
        this.reviewRepository = reviewRepository;
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Review createReview(
            Long customerId,
            Long bookingId,
            Integer rating,
            String comment) {

        if (rating == null || rating < 1 || rating > 5) {
            throw new IllegalArgumentException(
                    "Rating must be between 1 and 5");
        }

        User customer = userRepository.findById(customerId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Customer not found"));

        if (!"CUSTOMER".equals(customer.getRole().name())) {
            throw new IllegalArgumentException(
                    "Only customers can submit reviews");
        }

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Booking not found"));

        if (!booking.getCustomer().getId().equals(customerId)) {
            throw new IllegalArgumentException(
                    "You can only review your own bookings");
        }

        if (booking.getStatus() != BookingStatus.COMPLETED) {
            throw new IllegalArgumentException(
                    "Only completed bookings can be reviewed");
        }

        if (reviewRepository.existsByBookingId(bookingId)) {
            throw new IllegalArgumentException(
                    "This booking has already been reviewed");
        }

        Review review = new Review();
        review.setBooking(booking);
        review.setRating(rating);
        review.setComment(comment == null ? null : comment.trim());

        return reviewRepository.save(review);
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getReviewsForService(
            Long serviceListingId) {

        return reviewRepository
                .findByBookingServiceListingIdOrderByCreatedAtDesc(
                        serviceListingId)
                .stream()
                .map(this::toReviewResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getReviewsForProvider(Long providerId) {

        return reviewRepository
                .findByBookingServiceListingProviderIdOrderByCreatedAtDesc(
                        providerId)
                .stream()
                .map(this::toReviewResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public RatingSummaryResponse getProviderRatingSummary(Long providerId) {

        Object result =
                reviewRepository.getProviderRatingSummary(providerId);

        return toRatingSummary(providerId, result);
    }

    @Transactional(readOnly = true)
    public RatingSummaryResponse getServiceRatingSummary(
            Long serviceListingId) {

        Object result =
                reviewRepository.getServiceRatingSummary(serviceListingId);

        return toRatingSummary(serviceListingId, result);
    }

    private ReviewResponse toReviewResponse(Review review) {

        Booking booking = review.getBooking();

        return new ReviewResponse(
                review.getId(),
                review.getRating(),
                review.getComment(),
                review.getCreatedAt(),
                booking.getId(),
                booking.getServiceListing().getId(),
                booking.getCustomer().getFullName()
        );
    }

    private RatingSummaryResponse toRatingSummary(
            Long targetId,
            Object result) {

        Object[] values;

        if (result instanceof Object[] array
                && array.length == 1
                && array[0] instanceof Object[] nestedArray) {
            values = nestedArray;
        } else if (result instanceof Object[] array) {
            values = array;
        } else {
            throw new IllegalStateException(
                    "Unexpected rating summary query result");
        }

        Double averageRating = values[0] == null
                ? 0.0
                : ((Number) values[0]).doubleValue();

        Long totalReviews = ((Number) values[1]).longValue();

        averageRating = Math.round(averageRating * 100.0) / 100.0;

        return new RatingSummaryResponse(
                targetId,
                averageRating,
                totalReviews
        );
    }
}
