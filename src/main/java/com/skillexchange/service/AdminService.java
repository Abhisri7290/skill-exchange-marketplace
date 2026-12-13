
package com.skillexchange.service;

import com.skillexchange.repository.UserRepository;
import com.skillexchange.repository.ServiceListingRepository;
import com.skillexchange.repository.BookingRepository;
import com.skillexchange.repository.ReviewRepository;
import com.skillexchange.entity.Role;

import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final ServiceListingRepository serviceListingRepository;
    private final BookingRepository bookingRepository;
    private final ReviewRepository reviewRepository;

    public AdminService(
            UserRepository userRepository,
            ServiceListingRepository serviceListingRepository,
            BookingRepository bookingRepository,
            ReviewRepository reviewRepository) {

        this.userRepository = userRepository;
        this.serviceListingRepository = serviceListingRepository;
        this.bookingRepository = bookingRepository;
        this.reviewRepository = reviewRepository;
    }

    public Map<String, Long> getDashboardStatistics() {

        Map<String, Long> statistics = new LinkedHashMap<>();

        statistics.put("totalUsers", userRepository.count());
        statistics.put("totalCustomers",
                userRepository.countByRole(Role.CUSTOMER));
        statistics.put("totalProviders",
                userRepository.countByRole(Role.PROVIDER));
        statistics.put("totalServices",
                serviceListingRepository.count());
        statistics.put("totalBookings", bookingRepository.count());
        statistics.put("totalReviews", reviewRepository.count());

        return statistics;
    }
}
