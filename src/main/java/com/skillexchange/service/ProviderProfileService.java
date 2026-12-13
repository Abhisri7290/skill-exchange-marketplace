package com.skillexchange.service;

import com.skillexchange.dto.ProviderProfileResponse;
import com.skillexchange.dto.RatingSummaryResponse;
import com.skillexchange.entity.Role;
import com.skillexchange.entity.ServiceListing;
import com.skillexchange.entity.User;
import com.skillexchange.repository.ServiceListingRepository;
import com.skillexchange.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProviderProfileService {

    private final UserRepository userRepository;
    private final ServiceListingRepository serviceListingRepository;
    private final ReviewService reviewService;

    public ProviderProfileService(
            UserRepository userRepository,
            ServiceListingRepository serviceListingRepository,
            ReviewService reviewService) {
        this.userRepository = userRepository;
        this.serviceListingRepository = serviceListingRepository;
        this.reviewService = reviewService;
    }

    @Transactional(readOnly = true)
    public ProviderProfileResponse getProviderProfile(Long providerId) {

        User provider = userRepository.findById(providerId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Provider not found"));

        if (provider.getRole() != Role.PROVIDER) {
            throw new IllegalArgumentException(
                    "The requested user is not a service provider");
        }

        RatingSummaryResponse ratingSummary =
                reviewService.getProviderRatingSummary(providerId);

        List<ServiceListing> activeListings =
                serviceListingRepository.findByProviderId(providerId)
                        .stream()
                        .filter(ServiceListing::isActive)
                        .toList();

        return new ProviderProfileResponse(
                provider.getId(),
                provider.getFullName(),
                ratingSummary.getAverageRating(),
                ratingSummary.getTotalReviews(),
                (long) activeListings.size()
        );
    }

    @Transactional(readOnly = true)
    public List<ServiceListing> getProviderServices(Long providerId) {

        User provider = userRepository.findById(providerId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Provider not found"));

        if (provider.getRole() != Role.PROVIDER) {
            throw new IllegalArgumentException(
                    "The requested user is not a service provider");
        }

        return serviceListingRepository.findByProviderId(providerId)
                .stream()
                .filter(ServiceListing::isActive)
                .toList();
    }
}