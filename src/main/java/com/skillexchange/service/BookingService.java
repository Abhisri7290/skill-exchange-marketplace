package com.skillexchange.service;

import com.skillexchange.entity.Booking;
import com.skillexchange.entity.BookingStatus;
import com.skillexchange.entity.ServiceListing;
import com.skillexchange.entity.User;
import com.skillexchange.entity.Role;
import com.skillexchange.repository.BookingRepository;
import com.skillexchange.repository.ServiceListingRepository;
import com.skillexchange.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final ServiceListingRepository serviceListingRepository;
    private final UserRepository userRepository;

    public BookingService(
            BookingRepository bookingRepository,
            ServiceListingRepository serviceListingRepository,
            UserRepository userRepository) {
        this.bookingRepository = bookingRepository;
        this.serviceListingRepository = serviceListingRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Booking createBooking(String customerEmail, Long serviceListingId) {

        User customer = userRepository.findByEmail(customerEmail)
                .orElseThrow(() ->
                        new IllegalArgumentException("Customer not found"));

        if (customer.getRole() != Role.CUSTOMER) {
            throw new IllegalArgumentException(
                    "Only customers can book services");
        }

        ServiceListing listing = serviceListingRepository
                .findById(serviceListingId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Service listing not found"));

        if (!listing.isActive()) {
            throw new IllegalArgumentException(
                    "This service listing is not active");
        }

        if (listing.getProvider().getId().equals(customer.getId())) {
            throw new IllegalArgumentException(
                    "You cannot book your own service");
        }

        Booking booking = new Booking();
        booking.setCustomer(customer);
        booking.setServiceListing(listing);
        booking.setStatus(BookingStatus.PENDING);

        return bookingRepository.save(booking);
    }

    public List<Booking> getCustomerBookings(Long customerId) {
        return bookingRepository.findByCustomerId(customerId);
    }

    
    public List<Booking> getProviderBookings(Long providerId) {
    User provider = userRepository.findById(providerId)
            .orElseThrow(() ->
                    new IllegalArgumentException("Provider not found"));

    if (provider.getRole() != Role.PROVIDER) {
        throw new IllegalArgumentException(
                "Only providers can view incoming bookings");
    }

    return bookingRepository.findByServiceListingProviderId(providerId);
    }

@Transactional
public Booking updateBookingStatus(
        Long providerId,
        Long bookingId,
        BookingStatus newStatus) {

    User provider = userRepository.findById(providerId)
            .orElseThrow(() ->
                    new IllegalArgumentException("Provider not found"));

    if (provider.getRole() != Role.PROVIDER) {
        throw new IllegalArgumentException(
                "Only providers can update booking status");
    }

    if (newStatus != BookingStatus.ACCEPTED
            && newStatus != BookingStatus.REJECTED) {
        throw new IllegalArgumentException(
                "Invalid booking status");
    }

    Booking booking = bookingRepository.findById(bookingId)
            .orElseThrow(() ->
                    new IllegalArgumentException("Booking not found"));

    if (!booking.getServiceListing().getProvider().getId()
            .equals(providerId)) {
        throw new IllegalArgumentException(
                "You cannot update another provider's booking");
    }

    if (booking.getStatus() != BookingStatus.PENDING) {
        throw new IllegalArgumentException(
                "Only pending bookings can be accepted or rejected");
    }

    booking.setStatus(newStatus);

    return bookingRepository.save(booking);
}
        
        @Transactional
public Booking cancelBooking(Long customerId, Long bookingId) {

    User customer = userRepository.findById(customerId)
            .orElseThrow(() ->
                    new IllegalArgumentException("Customer not found"));

    if (customer.getRole() != Role.CUSTOMER) {
        throw new IllegalArgumentException(
                "Only customers can cancel bookings");
    }

    Booking booking = bookingRepository.findById(bookingId)
            .orElseThrow(() ->
                    new IllegalArgumentException("Booking not found"));

    if (!booking.getCustomer().getId().equals(customerId)) {
        throw new IllegalArgumentException(
                "You cannot cancel another customer's booking");
    }

    if (booking.getStatus() != BookingStatus.PENDING) {
        throw new IllegalArgumentException(
                "Only pending bookings can be cancelled");
    }

    booking.setStatus(BookingStatus.CANCELLED);

    return bookingRepository.save(booking);
        }
@Transactional
public Booking completeBooking(Long providerId, Long bookingId) {

    User provider = userRepository.findById(providerId)
            .orElseThrow(() ->
                    new IllegalArgumentException("Provider not found"));

    if (provider.getRole() != Role.PROVIDER) {
        throw new IllegalArgumentException(
                "Only providers can complete bookings");
    }

    Booking booking = bookingRepository.findById(bookingId)
            .orElseThrow(() ->
                    new IllegalArgumentException("Booking not found"));

    if (!booking.getServiceListing().getProvider().getId()
            .equals(providerId)) {
        throw new IllegalArgumentException(
                "You cannot complete another provider's booking");
    }

    if (booking.getStatus() != BookingStatus.ACCEPTED) {
        throw new IllegalArgumentException(
                "Only accepted bookings can be completed");
    }

    booking.setStatus(BookingStatus.COMPLETED);

    return bookingRepository.save(booking);
}


}
