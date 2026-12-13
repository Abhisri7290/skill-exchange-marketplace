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

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ReviewControllerTest {

        private static final String CUSTOMER_EMAIL = "demo@example.com";
        private static final String PROVIDER_EMAIL = "provider@example.com";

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

        private JwtRequestPostProcessor authenticatedAs(String email) {
                return jwt().jwt(token -> token.subject(email));
        }

        private User getCustomer() {
                return userRepository.findByEmail(CUSTOMER_EMAIL)
                                .orElseThrow(() -> new AssertionError("Test customer not found"));
        }

        private User getProvider() {
                return userRepository.findByEmail(PROVIDER_EMAIL)
                                .orElseThrow(() -> new AssertionError("Test provider not found"));
        }

        private ServiceListing createListing() {
                ServiceListing listing = new ServiceListing();
                listing.setTitle("Review Test Service");
                listing.setDescription("Service created for review tests");
                listing.setCategory("Testing");
                listing.setPrice(new BigDecimal("100.00"));
                listing.setProvider(getProvider());
                listing.setActive(true);

                return serviceListingRepository.saveAndFlush(listing);
        }

        private Booking createBooking(BookingStatus bookingStatus) {
                Booking booking = new Booking();
                booking.setCustomer(getCustomer());
                booking.setServiceListing(createListing());
                booking.setStatus(bookingStatus);

                return bookingRepository.saveAndFlush(booking);
        }

        private String reviewJson(int rating, String comment) {
                return """
                                {
                                    "rating": %d,
                                    "comment": "%s"
                                }
                                """.formatted(rating, comment);
        }

        private Review createExistingReview(Booking booking) {
                Review review = new Review();
                review.setBooking(booking);
                review.setRating(4);
                review.setComment("Existing review");

                return reviewRepository.saveAndFlush(review);
        }

        // 1. Authentication

        @Test
        void submitReviewWithoutAuthenticationShouldBeRejected()
                        throws Exception {
                mockMvc.perform(post("/api/reviews/1")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(reviewJson(5, "Excellent")))
                                .andExpect(status().isUnauthorized());
        }

        // 2. Successful review submission

        @Test
        void customerCanReviewCompletedBooking() throws Exception {
                Booking booking = createBooking(BookingStatus.COMPLETED);

                mockMvc.perform(post("/api/reviews/" + booking.getId())
                                .with(authenticatedAs(CUSTOMER_EMAIL))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(reviewJson(5, "Excellent service!")))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.message")
                                                .value("Review submitted successfully"))
                                .andExpect(jsonPath("$.reviewId").isNumber())
                                .andExpect(jsonPath("$.bookingId")
                                                .value(booking.getId()))
                                .andExpect(jsonPath("$.rating").value(5))
                                .andExpect(jsonPath("$.comment")
                                                .value("Excellent service!"))
                                .andExpect(jsonPath("$.createdAt").isNotEmpty());
        }

        // 3. Rating validation

        @Test
        void ratingBelowOneShouldBeRejected() throws Exception {
                Booking booking = createBooking(BookingStatus.COMPLETED);

                mockMvc.perform(post("/api/reviews/" + booking.getId())
                                .with(authenticatedAs(CUSTOMER_EMAIL))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(reviewJson(0, "Invalid rating")))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.error")
                                                .value("Rating must be between 1 and 5"));
        }

        @Test
        void ratingAboveFiveShouldBeRejected() throws Exception {
                Booking booking = createBooking(BookingStatus.COMPLETED);

                mockMvc.perform(post("/api/reviews/" + booking.getId())
                                .with(authenticatedAs(CUSTOMER_EMAIL))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(reviewJson(6, "Invalid rating")))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.error")
                                                .value("Rating must be between 1 and 5"));
        }

        @Test
        void missingRatingShouldBeRejected() throws Exception {
                Booking booking = createBooking(BookingStatus.COMPLETED);

                mockMvc.perform(post("/api/reviews/" + booking.getId())
                                .with(authenticatedAs(CUSTOMER_EMAIL))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                {
                                                    "comment": "Missing rating"
                                                }
                                                """))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.error")
                                                .value("Rating must be between 1 and 5"));
        }

        // 4. Booking validation

        @Test
        void reviewForNonexistentBookingShouldBeRejected()
                        throws Exception {
                mockMvc.perform(post("/api/reviews/999999")
                                .with(authenticatedAs(CUSTOMER_EMAIL))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(reviewJson(5, "Excellent")))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.error")
                                                .value("Booking not found"));
        }

        @Test
        void reviewForPendingBookingShouldBeRejected()
                        throws Exception {
                Booking booking = createBooking(BookingStatus.PENDING);

                mockMvc.perform(post("/api/reviews/" + booking.getId())
                                .with(authenticatedAs(CUSTOMER_EMAIL))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(reviewJson(5, "Not completed")))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.error")
                                                .value("Only completed bookings can be reviewed"));
        }

        @Test
        void reviewForAcceptedBookingShouldBeRejected()
                        throws Exception {
                Booking booking = createBooking(BookingStatus.ACCEPTED);

                mockMvc.perform(post("/api/reviews/" + booking.getId())
                                .with(authenticatedAs(CUSTOMER_EMAIL))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(reviewJson(5, "Not completed")))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.error")
                                                .value("Only completed bookings can be reviewed"));
        }

        @Test
        void customerCannotReviewAnotherCustomersBooking()
                        throws Exception {
                Booking booking = createBooking(BookingStatus.COMPLETED);

                User anotherCustomer = new User();
                anotherCustomer.setFullName("Another Review Customer");
                anotherCustomer.setEmail("another-review-customer@example.com");
                anotherCustomer.setPasswordHash("test-password");
                anotherCustomer.setRole(Role.CUSTOMER);
                userRepository.saveAndFlush(anotherCustomer);

                mockMvc.perform(post("/api/reviews/" + booking.getId())
                                .with(authenticatedAs(
                                                "another-review-customer@example.com"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(reviewJson(5, "Not my booking")))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.error")
                                                .value("You can only review your own bookings"));
        }

        @Test
        void providerCannotSubmitReview() throws Exception {
                Booking booking = createBooking(BookingStatus.COMPLETED);

                mockMvc.perform(post("/api/reviews/" + booking.getId())
                                .with(authenticatedAs(PROVIDER_EMAIL))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(reviewJson(5, "Provider review")))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.error")
                                                .value("Only customers can submit reviews"));
        }

        // 5. Duplicate review prevention

        @Test
        void customerCannotReviewSameBookingTwice() throws Exception {
                Booking booking = createBooking(BookingStatus.COMPLETED);

                mockMvc.perform(post("/api/reviews/" + booking.getId())
                                .with(authenticatedAs(CUSTOMER_EMAIL))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(reviewJson(5, "First review")))
                                .andExpect(status().isCreated());

                mockMvc.perform(post("/api/reviews/" + booking.getId())
                                .with(authenticatedAs(CUSTOMER_EMAIL))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(reviewJson(4, "Second review")))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.error")
                                                .value("This booking has already been reviewed"));
        }

        @Test
        void existingReviewShouldPreventAnotherReview()
                        throws Exception {
                Booking booking = createBooking(BookingStatus.COMPLETED);
                createExistingReview(booking);

                mockMvc.perform(post("/api/reviews/" + booking.getId())
                                .with(authenticatedAs(CUSTOMER_EMAIL))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(reviewJson(5, "Duplicate review")))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.error")
                                                .value("This booking has already been reviewed"));
        }

        // 6. Retrieve service reviews

        @Test
        void getReviewsForServiceShouldReturnOk() throws Exception {
                ServiceListing listing = createListing();

                mockMvc.perform(get("/api/reviews/service/" + listing.getId())
                                .with(authenticatedAs(CUSTOMER_EMAIL)))
                                .andExpect(status().isOk());
        }

        @Test
        void getReviewsForServiceShouldIncludeExistingReview()
                        throws Exception {
                Booking booking = createBooking(BookingStatus.COMPLETED);
                createExistingReview(booking);

                Long listingId = booking.getServiceListing().getId();

                mockMvc.perform(get("/api/reviews/service/" + listingId)
                                .with(authenticatedAs(CUSTOMER_EMAIL)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$[0].rating").value(4))
                                .andExpect(jsonPath("$[0].comment")
                                                .value("Existing review"));
        }

        // 7. Retrieve provider reviews

        @Test
        void getReviewsForProviderShouldReturnOk() throws Exception {
                mockMvc.perform(get("/api/reviews/provider/"
                                + getProvider().getId())
                                .with(authenticatedAs(CUSTOMER_EMAIL)))
                                .andExpect(status().isOk());
        }

        @Test
        void getReviewsForProviderShouldIncludeExistingReview()
                        throws Exception {
                Booking booking = createBooking(BookingStatus.COMPLETED);
                createExistingReview(booking);

                Long providerId = booking.getServiceListing()
                                .getProvider().getId();

                mockMvc.perform(get("/api/reviews/provider/" + providerId)
                                .with(authenticatedAs(CUSTOMER_EMAIL)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$[0].rating").value(4))
                                .andExpect(jsonPath("$[0].comment")
                                                .value("Existing review"));
        }
}
