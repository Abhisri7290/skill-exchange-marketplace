package com.skillexchange;

import com.skillexchange.entity.Booking;
import com.skillexchange.entity.BookingStatus;
import com.skillexchange.entity.Review;
import com.skillexchange.entity.Role;
import com.skillexchange.entity.ServiceListing;
import com.skillexchange.entity.User;
import com.skillexchange.repository.BookingRepository;
import com.skillexchange.repository.ReviewRepository;
import com.skillexchange.repository.ServiceListingRepository;
import com.skillexchange.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ReviewRatingSummaryTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ServiceListingRepository serviceListingRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    private User customer;
    private User provider;
    private ServiceListing serviceListing;

    @BeforeEach
    void setUp() {
        customer = createUser(
                "rating-customer@example.com",
                "Rating Customer",
                Role.CUSTOMER
        );

        provider = createUser(
                "rating-provider@example.com",
                "Rating Provider",
                Role.PROVIDER
        );

        serviceListing = createServiceListing(provider);
    }

@Test
void providerSummaryShouldReturnAverageAndReviewCount()
        throws Exception {

    createReview(5);
    createReview(4);
    createReview(3);

    mockMvc.perform(get(
                    "/api/reviews/provider/{providerId}/summary",
                    provider.getId())
                    .with(jwt().jwt(token ->
                            token.subject("rating-provider@example.com"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.targetId")
                    .value(provider.getId().intValue()))
            .andExpect(jsonPath("$.averageRating").value(4.0))
            .andExpect(jsonPath("$.totalReviews").value(3));
}

@Test
void providerWithoutReviewsShouldReturnZeroSummary()
        throws Exception {

    mockMvc.perform(get(
                    "/api/reviews/provider/{providerId}/summary",
                    provider.getId())
                    .with(jwt().jwt(token ->
                            token.subject("rating-provider@example.com"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.targetId")
                    .value(provider.getId().intValue()))
            .andExpect(jsonPath("$.averageRating").value(0.0))
            .andExpect(jsonPath("$.totalReviews").value(0));
}

@Test
void serviceSummaryShouldReturnAverageAndReviewCount()
        throws Exception {

    createReview(5);
    createReview(4);
    createReview(2);

    mockMvc.perform(get(
                    "/api/reviews/service/{serviceListingId}/summary",
                    serviceListing.getId())
                    .with(jwt().jwt(token ->
                            token.subject("rating-provider@example.com"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.targetId")
                    .value(serviceListing.getId().intValue()))
            .andExpect(jsonPath("$.averageRating").value(3.67))
            .andExpect(jsonPath("$.totalReviews").value(3));
}

@Test
void providerSummaryShouldRoundAverageToTwoDecimalPlaces()
        throws Exception {

    createReview(5);
    createReview(4);
    createReview(4);

    mockMvc.perform(get(
                    "/api/reviews/provider/{providerId}/summary",
                    provider.getId())
                    .with(jwt().jwt(token ->
                            token.subject("rating-provider@example.com"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.averageRating").value(4.33))
            .andExpect(jsonPath("$.totalReviews").value(3));
}


    private User createUser(
            String email,
            String fullName,
            Role role) {

        User user = new User();
        user.setEmail(email);
        user.setFullName(fullName);
        user.setPasswordHash("test-password-hash");
        user.setRole(role);

        return userRepository.save(user);
    }
private ServiceListing createServiceListing(User listingProvider) {
    ServiceListing listing = new ServiceListing();

    listing.setProvider(listingProvider);
    listing.setTitle("Rating Test Service");
    listing.setDescription("Service created for rating tests");
    listing.setCategory("General");
    listing.setPrice(new java.math.BigDecimal("100.00"));
    listing.setActive(true);

    return serviceListingRepository.save(listing);
}



    private void createReview(Integer rating) {
        Booking booking = new Booking();
        booking.setCustomer(customer);
        booking.setServiceListing(serviceListing);
        booking.setStatus(BookingStatus.COMPLETED);

        Booking savedBooking = bookingRepository.save(booking);

        Review review = new Review();
        review.setBooking(savedBooking);
        review.setRating(rating);
        review.setComment("Test review");

        reviewRepository.save(review);
    }
}
