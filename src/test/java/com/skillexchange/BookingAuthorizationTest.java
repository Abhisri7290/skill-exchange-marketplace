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
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BookingAuthorizationTest {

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
    private User anotherCustomer;
    private User anotherProvider;

    private ServiceListing listing;
    private Booking pendingBooking;
    private Booking acceptedBooking;

    @BeforeEach
    void setUp() {
        customer = userRepository.findByEmail(CUSTOMER_EMAIL)
                .orElseThrow(() ->
                        new AssertionError("Test customer not found"));

        provider = userRepository.findByEmail(PROVIDER_EMAIL)
                .orElseThrow(() ->
                        new AssertionError("Test provider not found"));

        anotherCustomer = createUser(
                "booking-customer-test@example.com",
                "Booking Test Customer",
                Role.CUSTOMER);

        anotherProvider = createUser(
                "booking-provider-test@example.com",
                "Booking Test Provider",
                Role.PROVIDER);

        listing = createListing(provider, "Provider Test Listing");

        ServiceListing anotherListing =
                createListing(anotherProvider, "Another Provider Listing");

        pendingBooking = createBooking(customer, listing,
                BookingStatus.PENDING);

        acceptedBooking = createBooking(customer, listing,
                BookingStatus.ACCEPTED);

        // Booking owned by another customer, used to test ownership.
        createBooking(anotherCustomer, listing, BookingStatus.PENDING);

        // Booking belonging to another provider, used to test provider ownership.
        createBooking(customer, anotherListing, BookingStatus.PENDING);
    }

    private JwtRequestPostProcessor authenticatedAs(String email) {
        return jwt().jwt(token -> token.subject(email));
    }

    private User createUser(String email, String fullName, Role role) {
        User user = new User();
        user.setEmail(email);
        user.setFullName(fullName);
        user.setPasswordHash("test-password");
        user.setRole(role);

        return userRepository.saveAndFlush(user);
    }

    private ServiceListing createListing(User listingProvider, String title) {
        ServiceListing serviceListing = new ServiceListing();
        serviceListing.setTitle(title);
        serviceListing.setDescription("Test service description");
        serviceListing.setCategory("Testing");
        serviceListing.setPrice(new BigDecimal("250.00"));
        serviceListing.setProvider(listingProvider);
        serviceListing.setActive(true);

        return serviceListingRepository.saveAndFlush(serviceListing);
    }

    private Booking createBooking(
            User bookingCustomer,
            ServiceListing serviceListing,
            BookingStatus status) {

        Booking booking = new Booking();
        booking.setCustomer(bookingCustomer);
        booking.setServiceListing(serviceListing);
        booking.setStatus(status);

        return bookingRepository.saveAndFlush(booking);
    }

    // 1. Unauthenticated users cannot view their bookings.
    @Test
    void unauthenticatedUserCannotViewMyBookings() throws Exception {
        mockMvc.perform(get("/api/bookings/my-bookings"))
                .andExpect(status().isUnauthorized());
    }

    // 2. Unauthenticated users cannot view incoming provider bookings.
    @Test
    void unauthenticatedUserCannotViewProviderBookings() throws Exception {
        mockMvc.perform(get("/api/bookings/provider-bookings"))
                .andExpect(status().isUnauthorized());
    }

    // 3. Unauthenticated users cannot create bookings.
    @Test
    void unauthenticatedUserCannotCreateBooking() throws Exception {
        mockMvc.perform(post("/api/bookings/" + listing.getId()))
                .andExpect(status().isUnauthorized());
    }

    // 4. Unauthenticated users cannot accept bookings.
    @Test
    void unauthenticatedUserCannotAcceptBooking() throws Exception {
        mockMvc.perform(patch(
                        "/api/bookings/" + pendingBooking.getId() + "/accept"))
                .andExpect(status().isUnauthorized());
    }

    // 5. Customers cannot accept bookings.
    @Test
    void customerCannotAcceptBooking() throws Exception {
        mockMvc.perform(patch(
                        "/api/bookings/" + pendingBooking.getId() + "/accept")
                        .with(authenticatedAs(CUSTOMER_EMAIL)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("Only providers can update booking status"));
    }

    // 6. Customers cannot reject bookings.
    @Test
    void customerCannotRejectBooking() throws Exception {
        mockMvc.perform(patch(
                        "/api/bookings/" + pendingBooking.getId() + "/reject")
                        .with(authenticatedAs(CUSTOMER_EMAIL)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("Only providers can update booking status"));
    }

    // 7. Providers cannot accept another provider's booking.
    @Test
    void providerCannotAcceptAnotherProvidersBooking() throws Exception {
        Booking anotherProvidersBooking = bookingRepository
                .findByServiceListingProviderId(anotherProvider.getId())
                .stream()
                .filter(b -> b.getStatus() == BookingStatus.PENDING)
                .findFirst()
                .orElseThrow();

        mockMvc.perform(patch(
                        "/api/bookings/" + anotherProvidersBooking.getId()
                                + "/accept")
                        .with(authenticatedAs(PROVIDER_EMAIL)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("You cannot update another provider's booking"));
    }

    // 8. Providers cannot reject another provider's booking.
    @Test
    void providerCannotRejectAnotherProvidersBooking() throws Exception {
        Booking anotherProvidersBooking = bookingRepository
                .findByServiceListingProviderId(anotherProvider.getId())
                .stream()
                .filter(b -> b.getStatus() == BookingStatus.PENDING)
                .findFirst()
                .orElseThrow();

        mockMvc.perform(patch(
                        "/api/bookings/" + anotherProvidersBooking.getId()
                                + "/reject")
                        .with(authenticatedAs(PROVIDER_EMAIL)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("You cannot update another provider's booking"));
    }

    // 9. Customers cannot cancel another customer's booking.
    @Test
    void customerCannotCancelAnotherCustomersBooking() throws Exception {
        Booking anotherCustomersBooking = bookingRepository
                .findByCustomerId(anotherCustomer.getId())
                .stream()
                .filter(b -> b.getStatus() == BookingStatus.PENDING)
                .findFirst()
                .orElseThrow();

        mockMvc.perform(patch(
                        "/api/bookings/" + anotherCustomersBooking.getId()
                                + "/cancel")
                        .with(authenticatedAs(CUSTOMER_EMAIL)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("You cannot cancel another customer's booking"));
    }

    // 10. Customers can cancel their own pending bookings.
    @Test
    void customerCanCancelOwnPendingBooking() throws Exception {
        mockMvc.perform(patch(
                        "/api/bookings/" + pendingBooking.getId() + "/cancel")
                        .with(authenticatedAs(CUSTOMER_EMAIL)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message")
                        .value("Booking cancelled successfully"))
                .andExpect(jsonPath("$.bookingId")
                        .value(pendingBooking.getId()))
                .andExpect(jsonPath("$.status")
                        .value("CANCELLED"));
    }

    // 11. Customers cannot cancel bookings that have already been accepted.
    @Test
    void customerCannotCancelAcceptedBooking() throws Exception {
        mockMvc.perform(patch(
                        "/api/bookings/" + acceptedBooking.getId() + "/cancel")
                        .with(authenticatedAs(CUSTOMER_EMAIL)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("Only pending bookings can be cancelled"));
    }

    // 12. Providers cannot cancel customer bookings.
    @Test
    void providerCannotCancelCustomerBooking() throws Exception {
        mockMvc.perform(patch(
                        "/api/bookings/" + pendingBooking.getId() + "/cancel")
                        .with(authenticatedAs(PROVIDER_EMAIL)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("Only customers can cancel bookings"));
    }

    // 13. Providers can accept their own pending bookings.
    @Test
    void providerCanAcceptOwnPendingBooking() throws Exception {
        mockMvc.perform(patch(
                        "/api/bookings/" + pendingBooking.getId() + "/accept")
                        .with(authenticatedAs(PROVIDER_EMAIL)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message")
                        .value("Booking accepted successfully"))
                .andExpect(jsonPath("$.status")
                        .value("ACCEPTED"));
    }
}
