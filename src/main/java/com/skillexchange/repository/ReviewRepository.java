package com.skillexchange.repository;

import com.skillexchange.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    boolean existsByBookingId(Long bookingId);

    List<Review> findByBookingServiceListingIdOrderByCreatedAtDesc(
            Long serviceListingId);

    List<Review> findByBookingServiceListingProviderIdOrderByCreatedAtDesc(
            Long providerId);
         @Query("""
        SELECT AVG(r.rating), COUNT(r)
        FROM Review r
        WHERE r.booking.serviceListing.provider.id = :providerId
        """)
    Object[] getProviderRatingSummary(
            @Param("providerId") Long providerId);

    @Query("""
        SELECT AVG(r.rating), COUNT(r)
        FROM Review r
        WHERE r.booking.serviceListing.id = :serviceListingId
        """)
    Object[] getServiceRatingSummary(
            @Param("serviceListingId") Long serviceListingId);
}
