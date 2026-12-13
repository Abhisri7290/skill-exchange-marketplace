package com.skillexchange;

import com.skillexchange.entity.Booking;
import com.skillexchange.entity.BookingStatus;
import com.skillexchange.entity.Role;
import com.skillexchange.entity.ServiceListing;
import com.skillexchange.entity.User;
import com.skillexchange.repository.BookingRepository;
import com.skillexchange.repository.ServiceListingRepository;
import com.skillexchange.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BookingEdgeCasesTest {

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

    private User customer;
    private User provider;
    private ServiceListing activeListing;
    private ServiceListing inactiveListing;
    private Booking pendingBooking;
    private Booking acceptedBooking;
    private Booking rejectedBooking;

    @BeforeEach
    void setUp() {
        customer = userRepository.findByEmail(CUSTOMER_EMAIL)
                .orElseThrow(() ->
                        new AssertionError("Test customer not found"));

        provider = userRepository.findByEmail(PROVIDER_EMAIL)
                .orElseThrow(() ->
                        new AssertionError("Test provider not found"));

        activeListing = createListing(true);
        inactiveListing = createListing(false);

        pendingBooking = createBooking(activeListing, BookingStatus.PENDING);
        acceptedBooking = createBooking(activeListing, BookingStatus.ACCEPTED);
        rejectedBooking = createBooking(activeListing, BookingStatus.REJECTED);
    }

    private JwtRequestPostProcessor authenticatedAs(String email) {
        return jwt().jwt(token -> token.subject(email));
    }

    private ServiceListing createListing(boolean active) {
        ServiceListing listing = new ServiceListing();
        listing.setTitle(active ? "Active Test Service" : "Inactive Test Service");
        listing.setDescription("Test service description");
        listing.setCategory("Testing");
        listing.setPrice(new BigDecimal("300.00"));
        listing.setProvider(provider);
        listing.setActive(active);

        return serviceListingRepository.saveAndFlush(listing);
    }

    private Booking createBooking(
            ServiceListing listing,
            BookingStatus bookingStatus) {

        Booking booking = new Booking();
        booking.setCustomer(customer);
        booking.setServiceListing(listing);
        booking.setStatus(bookingStatus);

        return bookingRepository.saveAndFlush(booking);
    }

    // 1. A customer cannot book a nonexistent listing.
    @Test
    void customerCannotBookNonexistentListing() throws Exception {
        mockMvc.perform(post("/api/bookings/99999999")
                        .with(authenticatedAs(CUSTOMER_EMAIL)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("Service listing not found"));
    }

    // 2. A customer cannot book an inactive listing.
    @Test
    void customerCannotBookInactiveListing() throws Exception {
        mockMvc.perform(post("/api/bookings/" + inactiveListing.getId())
                        .with(authenticatedAs(CUSTOMER_EMAIL)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("This service listing is not active"));
    }

    // 3. A provider cannot create a customer booking.
    @Test
    void providerCannotCreateBooking() throws Exception {
        mockMvc.perform(post("/api/bookings/" + activeListing.getId())
                        .with(authenticatedAs(PROVIDER_EMAIL)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("Only customers can book services"));
    }

    // 4. A customer cannot book their own service.
    @Test
    void customerCannotBookOwnService() throws Exception {
        ServiceListing customerOwnedListing = createListingFor(customer);

        mockMvc.perform(post("/api/bookings/" + customerOwnedListing.getId())
                        .with(authenticatedAs(CUSTOMER_EMAIL)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("You cannot book your own service"));
    }

    private ServiceListing createListingFor(User listingProvider) {
        ServiceListing listing = new ServiceListing();
        listing.setTitle("Customer-Owned Test Service");
        listing.setDescription("Test service description");
        listing.setCategory("Testing");
        listing.setPrice(new BigDecimal("150.00"));
        listing.setProvider(listingProvider);
        listing.setActive(true);

        return serviceListingRepository.saveAndFlush(listing);
    }

    // 5. Accepting a nonexistent booking is rejected.
    @Test
    void cannotAcceptNonexistentBooking() throws Exception {
        mockMvc.perform(patch("/api/bookings/99999999/accept")
                        .with(authenticatedAs(PROVIDER_EMAIL)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("Booking not found"));
    }

    // 6. Rejecting a nonexistent booking is rejected.
    @Test
    void cannotRejectNonexistentBooking() throws Exception {
        mockMvc.perform(patch("/api/bookings/99999999/reject")
                        .with(authenticatedAs(PROVIDER_EMAIL)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("Booking not found"));
    }

    // 7. Cancelling a nonexistent booking is rejected.
    @Test
    void cannotCancelNonexistentBooking() throws Exception {
        mockMvc.perform(patch("/api/bookings/99999999/cancel")
                        .with(authenticatedAs(CUSTOMER_EMAIL)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("Booking not found"));
    }

    // 8. An already accepted booking cannot be accepted again.
    @Test
    void cannotAcceptAlreadyAcceptedBooking() throws Exception {
        mockMvc.perform(patch(
                        "/api/bookings/" + acceptedBooking.getId() + "/accept")
                        .with(authenticatedAs(PROVIDER_EMAIL)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("Only pending bookings can be accepted or rejected"));
    }

    // 9. An already rejected booking cannot be rejected again.
    @Test
    void cannotRejectAlreadyRejectedBooking() throws Exception {
        mockMvc.perform(patch(
                        "/api/bookings/" + rejectedBooking.getId() + "/reject")
                        .with(authenticatedAs(PROVIDER_EMAIL)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("Only pending bookings can be accepted or rejected"));
    }

    // 10. A customer can create a booking with PENDING status.
    @Test
    void customerCanCreatePendingBooking() throws Exception {
        mockMvc.perform(post("/api/bookings/" + activeListing.getId())
                        .with(authenticatedAs(CUSTOMER_EMAIL)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message")
                        .value("Booking created successfully"))
                .andExpect(jsonPath("$.serviceListingId")
                        .value(activeListing.getId()))
                .andExpect(jsonPath("$.status")
                        .value("PENDING"));
    }
}
