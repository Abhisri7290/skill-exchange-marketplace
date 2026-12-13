package com.skillexchange;

import com.skillexchange.entity.Booking;
import com.skillexchange.entity.BookingStatus;
import com.skillexchange.entity.Role;
import com.skillexchange.entity.ServiceListing;
import com.skillexchange.entity.User;
import com.skillexchange.repository.BookingRepository;
import com.skillexchange.repository.ServiceListingRepository;
import com.skillexchange.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BookingControllerTest {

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

    /*
     * Authentication helper.
     *
     * The JWT principal name is set to the email address because
     * the controllers use authentication.getName() to find the user.
     */
    private JwtRequestPostProcessor authenticatedAs(String email) {
        return jwt().jwt(token -> token.subject(email));
    }

    /*
     * Find the existing customer and provider accounts.
     */
    private User getCustomer() {
        return userRepository.findByEmail(CUSTOMER_EMAIL)
                .orElseThrow(() ->
                        new AssertionError("Test customer not found: "
                                + CUSTOMER_EMAIL));
    }

    private User getProvider() {
        return userRepository.findByEmail(PROVIDER_EMAIL)
                .orElseThrow(() ->
                        new AssertionError("Test provider not found: "
                                + PROVIDER_EMAIL));
    }

    /*
     * Find an active listing belonging to the seeded provider.
     */
    private ServiceListing getActiveProviderListing() {
        return serviceListingRepository.findAll().stream()
                .filter(ServiceListing::isActive)
                .filter(listing -> listing.getProvider().getId()
                        .equals(getProvider().getId()))
                .findFirst()
                .orElseThrow(() ->
                        new AssertionError(
                                "No active listing found for test provider"));
    }

    /*
     * Create a pending booking for a given customer and listing.
     */
    private Booking createPendingBooking(User customer,
                                         ServiceListing listing) {
        Booking booking = new Booking();
        booking.setCustomer(customer);
        booking.setServiceListing(listing);
        booking.setStatus(BookingStatus.PENDING);
        return bookingRepository.saveAndFlush(booking);
    }

    // 1. Unauthenticated requests must be rejected.

    @Test
    void createBookingWithoutAuthenticationShouldBeRejected()
            throws Exception {
        mockMvc.perform(post("/api/bookings/2"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getMyBookingsWithoutAuthenticationShouldBeRejected()
            throws Exception {
        mockMvc.perform(get("/api/bookings/my-bookings"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getProviderBookingsWithoutAuthenticationShouldBeRejected()
            throws Exception {
        mockMvc.perform(get("/api/bookings/provider-bookings"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void acceptBookingWithoutAuthenticationShouldBeRejected()
            throws Exception {
        mockMvc.perform(patch("/api/bookings/1/accept"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectBookingWithoutAuthenticationShouldBeRejected()
            throws Exception {
        mockMvc.perform(patch("/api/bookings/1/reject"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void cancelBookingWithoutAuthenticationShouldBeRejected()
            throws Exception {
        mockMvc.perform(patch("/api/bookings/1/cancel"))
                .andExpect(status().isUnauthorized());
    }

    // 2. Booking creation.

    @Test
    void customerCanCreateBookingForActiveListing()
            throws Exception {
        ServiceListing listing = getActiveProviderListing();

        mockMvc.perform(post("/api/bookings/" + listing.getId())
                        .with(authenticatedAs(CUSTOMER_EMAIL)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message")
                        .value("Booking created successfully"))
                .andExpect(jsonPath("$.bookingId").isNumber())
                .andExpect(jsonPath("$.serviceListingId")
                        .value(listing.getId()))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void providerCannotCreateBooking()
            throws Exception {
        ServiceListing listing = getActiveProviderListing();

        mockMvc.perform(post("/api/bookings/" + listing.getId())
                        .with(authenticatedAs(PROVIDER_EMAIL)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("Only customers can book services"));
    }

    @Test
    void customerCannotBookOwnService()
            throws Exception {
        User provider = getProvider();
        ServiceListing listing = getActiveProviderListing();

        mockMvc.perform(post("/api/bookings/" + listing.getId())
                        .with(authenticatedAs(PROVIDER_EMAIL)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void bookingNonexistentListingShouldReturnBadRequest()
            throws Exception {
        mockMvc.perform(post("/api/bookings/999999")
                        .with(authenticatedAs(CUSTOMER_EMAIL)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("Service listing not found"));
    }

    @Test
    void bookingInactiveListingShouldReturnBadRequest()
            throws Exception {
        ServiceListing inactiveListing =
                serviceListingRepository.findAll().stream()
                        .filter(listing -> !listing.isActive())
                        .findFirst()
                        .orElse(null);

        if (inactiveListing == null) {
            User provider = getProvider();

            ServiceListing listing = new ServiceListing();
            listing.setTitle("Inactive booking test listing");
            listing.setDescription("Used to test inactive listings");
            listing.setCategory("Testing");
            listing.setPrice(new BigDecimal("100.00"));
            listing.setProvider(provider);
            listing.setActive(false);

            inactiveListing = serviceListingRepository.saveAndFlush(listing);
        }

        mockMvc.perform(post("/api/bookings/" + inactiveListing.getId())
                        .with(authenticatedAs(CUSTOMER_EMAIL)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("This service listing is not active"));
    }

    // 3. Viewing bookings.

    @Test
    void customerCanViewOwnBookings()
            throws Exception {
        User customer = getCustomer();
        ServiceListing listing = getActiveProviderListing();
        Booking booking = createPendingBooking(customer, listing);

        mockMvc.perform(get("/api/bookings/my-bookings")
                        .with(authenticatedAs(CUSTOMER_EMAIL)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.bookingId == "
                        + booking.getId() + ")]").exists());
    }

    @Test
    void providerCanViewIncomingBookings()
            throws Exception {
        User customer = getCustomer();
        ServiceListing listing = getActiveProviderListing();
        Booking booking = createPendingBooking(customer, listing);

        mockMvc.perform(get("/api/bookings/provider-bookings")
                        .with(authenticatedAs(PROVIDER_EMAIL)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.bookingId == "
                        + booking.getId() + ")]").exists());
    }

    @Test
    void customerCannotViewProviderBookings()
            throws Exception {
        mockMvc.perform(get("/api/bookings/provider-bookings")
                        .with(authenticatedAs(CUSTOMER_EMAIL)))
                .andExpect(status().isForbidden());
    }

    // 4. Accepting and rejecting bookings.

    @Test
    void providerCanAcceptOwnPendingBooking()
            throws Exception {
        Booking booking = createPendingBooking(
                getCustomer(), getActiveProviderListing());

        mockMvc.perform(patch("/api/bookings/" + booking.getId()
                        + "/accept")
                        .with(authenticatedAs(PROVIDER_EMAIL)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"));
    }

    @Test
    void providerCanRejectOwnPendingBooking()
            throws Exception {
        Booking booking = createPendingBooking(
                getCustomer(), getActiveProviderListing());

        mockMvc.perform(patch("/api/bookings/" + booking.getId()
                        + "/reject")
                        .with(authenticatedAs(PROVIDER_EMAIL)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REJECTED"));
    }

    @Test
    void customerCannotAcceptBooking()
            throws Exception {
        Booking booking = createPendingBooking(
                getCustomer(), getActiveProviderListing());

        mockMvc.perform(patch("/api/bookings/" + booking.getId()
                        + "/accept")
                        .with(authenticatedAs(CUSTOMER_EMAIL)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("Only providers can update booking status"));
    }

    @Test
    void providerCannotUpdateAnotherProvidersBooking()
            throws Exception {
        Booking booking = createPendingBooking(
                getCustomer(), getActiveProviderListing());

        User anotherProvider = new User();
        anotherProvider.setFullName("Another Test Provider");
        anotherProvider.setEmail("another-provider-test@example.com");
        anotherProvider.setPasswordHash("test-password");
        anotherProvider.setRole(Role.PROVIDER);
        anotherProvider = userRepository.saveAndFlush(anotherProvider);

        Long anotherProviderId = anotherProvider.getId();

        mockMvc.perform(patch("/api/bookings/" + booking.getId()
                        + "/accept")
                        .with(authenticatedAs(
                                "another-provider-test@example.com")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("You cannot update another provider's booking"));
    }

    @Test
    void cannotAcceptBookingThatIsNoLongerPending()
            throws Exception {
        Booking booking = createPendingBooking(
                getCustomer(), getActiveProviderListing());
        booking.setStatus(BookingStatus.ACCEPTED);
        bookingRepository.saveAndFlush(booking);

        mockMvc.perform(patch("/api/bookings/" + booking.getId()
                        + "/accept")
                        .with(authenticatedAs(PROVIDER_EMAIL)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("Only pending bookings can be accepted or rejected"));
    }

    // 5. Cancelling bookings.

    @Test
    void customerCanCancelOwnPendingBooking()
            throws Exception {
        Booking booking = createPendingBooking(
                getCustomer(), getActiveProviderListing());

        mockMvc.perform(patch("/api/bookings/" + booking.getId()
                        + "/cancel")
                        .with(authenticatedAs(CUSTOMER_EMAIL)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    void providerCannotCancelCustomerBooking()
            throws Exception {
        Booking booking = createPendingBooking(
                getCustomer(), getActiveProviderListing());

        mockMvc.perform(patch("/api/bookings/" + booking.getId()
                        + "/cancel")
                        .with(authenticatedAs(PROVIDER_EMAIL)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("Only customers can cancel bookings"));
    }

    @Test
    void customerCannotCancelAnotherCustomersBooking()
            throws Exception {
        Booking booking = createPendingBooking(
                getCustomer(), getActiveProviderListing());

        User anotherCustomer = new User();
        anotherCustomer.setFullName("Another Test Customer");
        anotherCustomer.setEmail("another-customer-test@example.com");
        anotherCustomer.setPasswordHash("test-password");
        anotherCustomer.setRole(Role.CUSTOMER);
        userRepository.saveAndFlush(anotherCustomer);

        mockMvc.perform(patch("/api/bookings/" + booking.getId()
                        + "/cancel")
                        .with(authenticatedAs(
                                "another-customer-test@example.com")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("You cannot cancel another customer's booking"));
    }

    @Test
    void cannotCancelBookingThatIsNoLongerPending()
            throws Exception {
        Booking booking = createPendingBooking(
                getCustomer(), getActiveProviderListing());
        booking.setStatus(BookingStatus.ACCEPTED);
        bookingRepository.saveAndFlush(booking);

        mockMvc.perform(patch("/api/bookings/" + booking.getId()
                        + "/cancel")
                        .with(authenticatedAs(CUSTOMER_EMAIL)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("Only pending bookings can be cancelled"));
    }

    // 6. Invalid booking IDs.

    @Test
    void acceptNonexistentBookingShouldReturnBadRequest()
            throws Exception {
        mockMvc.perform(patch("/api/bookings/999999/accept")
                        .with(authenticatedAs(PROVIDER_EMAIL)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Booking not found"));
    }

    @Test
    void rejectNonexistentBookingShouldReturnBadRequest()
            throws Exception {
        mockMvc.perform(patch("/api/bookings/999999/reject")
                        .with(authenticatedAs(PROVIDER_EMAIL)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Booking not found"));
    }

    @Test
    void cancelNonexistentBookingShouldReturnBadRequest()
            throws Exception {
        mockMvc.perform(patch("/api/bookings/999999/cancel")
                        .with(authenticatedAs(CUSTOMER_EMAIL)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Booking not found"));
    }
}
