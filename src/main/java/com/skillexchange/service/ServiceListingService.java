
package com.skillexchange.service;

import com.skillexchange.dto.CreateServiceListingRequest;
import com.skillexchange.entity.Role;
import com.skillexchange.entity.ServiceListing;
import com.skillexchange.entity.User;
import com.skillexchange.repository.ServiceListingRepository;
import com.skillexchange.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.skillexchange.dto.UpdateServiceListingRequest;
import com.skillexchange.repository.ReviewRepository;
import java.util.Comparator;
import java.util.List;

@Service
public class ServiceListingService {

        private final ServiceListingRepository serviceListingRepository;
        private final UserRepository userRepository;
        private final ReviewRepository reviewRepository;

        public ServiceListingService(
                        ServiceListingRepository serviceListingRepository,
                        UserRepository userRepository,
                        ReviewRepository reviewRepository) {

                this.serviceListingRepository = serviceListingRepository;
                this.userRepository = userRepository;
                this.reviewRepository = reviewRepository;
        }

        @Transactional
        public ServiceListing createListing(
                        String email,
                        CreateServiceListingRequest request) {

                User provider = userRepository.findByEmail(email)
                                .orElseThrow(() -> new IllegalArgumentException("User not found"));

                if (provider.getRole() != Role.PROVIDER) {
                        throw new IllegalArgumentException(
                                        "Only providers can create service listings");
                }

                ServiceListing listing = new ServiceListing();
                listing.setTitle(request.title().trim());
                listing.setDescription(request.description().trim());
                listing.setCategory(request.category().trim());
                listing.setPrice(request.price());
                listing.setProvider(provider);

                return serviceListingRepository.save(listing);
        }

        @Transactional(readOnly = true)
        public List<ServiceListing> getActiveListings() {
                return serviceListingRepository.findByActiveTrue();
        }

        @Transactional(readOnly = true)
        public List<ServiceListing> getProviderListings(String email) {

                User provider = userRepository.findByEmail(email)
                                .orElseThrow(() -> new IllegalArgumentException("Provider not found"));

                if (provider.getRole() != Role.PROVIDER) {
                        throw new IllegalArgumentException(
                                        "Only providers can view their service listings");
                }

                return serviceListingRepository.findByProviderId(provider.getId());
        }

        @Transactional
        public ServiceListing updateListing(
                        String email,
                        Long listingId,
                        UpdateServiceListingRequest request) {

                User provider = userRepository.findByEmail(email)
                                .orElseThrow(() -> new IllegalArgumentException("Provider not found"));

                if (provider.getRole() != Role.PROVIDER) {
                        throw new IllegalArgumentException(
                                        "Only providers can update service listings");
                }

                ServiceListing listing = serviceListingRepository.findById(listingId)
                                .orElseThrow(() -> new IllegalArgumentException("Service listing not found"));

                if (!listing.getProvider().getId().equals(provider.getId())) {
                        throw new IllegalArgumentException(
                                        "You can only update your own service listings");
                }

                listing.setTitle(request.title().trim());
                listing.setDescription(request.description().trim());
                listing.setCategory(request.category().trim());
                listing.setPrice(request.price());

                return serviceListingRepository.save(listing);
        }

        @Transactional
        public ServiceListing deactivateListing(String email, Long listingId) {

                User provider = userRepository.findByEmail(email)
                                .orElseThrow(() -> new IllegalArgumentException("Provider not found"));

                if (provider.getRole() != Role.PROVIDER) {
                        throw new IllegalArgumentException(
                                        "Only providers can deactivate service listings");
                }

                ServiceListing listing = serviceListingRepository.findById(listingId)
                                .orElseThrow(() -> new IllegalArgumentException("Service listing not found"));

                if (!listing.getProvider().getId().equals(provider.getId())) {
                        throw new IllegalArgumentException(
                                        "You can only deactivate your own service listings");
                }

                listing.setActive(false);

                return serviceListingRepository.save(listing);
        }

        @Transactional
        public ServiceListing reactivateListing(String email, Long listingId) {

                User provider = userRepository.findByEmail(email)
                                .orElseThrow(() -> new IllegalArgumentException("Provider not found"));

                if (provider.getRole() != Role.PROVIDER) {
                        throw new IllegalArgumentException(
                                        "Only providers can reactivate service listings");
                }

                ServiceListing listing = serviceListingRepository.findById(listingId)
                                .orElseThrow(() -> new IllegalArgumentException("Service listing not found"));

                if (!listing.getProvider().getId().equals(provider.getId())) {
                        throw new IllegalArgumentException(
                                        "You can only reactivate your own service listings");
                }

                listing.setActive(true);

                return serviceListingRepository.save(listing);
        }

        @Transactional(readOnly = true)
        public List<ServiceListing> searchActiveListings(
                        String keyword, String category) {

                boolean hasKeyword = keyword != null && !keyword.isBlank();
                boolean hasCategory = category != null && !category.isBlank();

                if (hasKeyword && hasCategory) {
                        return serviceListingRepository
                                        .findByTitleContainingIgnoreCaseAndCategoryIgnoreCaseAndActiveTrue(
                                                        keyword.trim(), category.trim());
                }

                if (hasCategory) {
                        return serviceListingRepository
                                        .findByCategoryIgnoreCaseAndActiveTrue(category.trim());
                }

                if (hasKeyword) {
                        return serviceListingRepository
                                        .findByTitleContainingIgnoreCaseAndActiveTrue(keyword.trim());
                }

                return serviceListingRepository.findByActiveTrue();
        }

        @Transactional(readOnly = true)
        public List<ServiceListing> getActiveListingsByPriceAsc() {
                return serviceListingRepository.findByActiveTrueOrderByPriceAsc();
        }

        @Transactional(readOnly = true)
        public List<ServiceListing> getActiveListingsByPriceDesc() {
                return serviceListingRepository.findByActiveTrueOrderByPriceDesc();
        }

        @Transactional(readOnly = true)
        public List<ServiceListing> searchAndSortActiveListings(
                        String keyword, String category, String sort) {

                List<ServiceListing> results = searchActiveListings(keyword, category);

                if ("priceAsc".equalsIgnoreCase(sort)) {
                        return results.stream()
                                        .sorted(Comparator.comparing(ServiceListing::getPrice))
                                        .toList();
                }

                if ("priceDesc".equalsIgnoreCase(sort)) {
                        return results.stream()
                                        .sorted(Comparator.comparing(
                                                        ServiceListing::getPrice).reversed())
                                        .toList();
                }

                if ("ratingDesc".equalsIgnoreCase(sort)) {
                        return results.stream()
                                        .sorted(Comparator.comparingDouble(
                                                        (ServiceListing listing) -> getServiceAverageRating(
                                                                        listing.getId()))
                                                        .reversed())
                                        .toList();
                }

                if ("ratingAsc".equalsIgnoreCase(sort)) {
                        return results.stream()
                                        .sorted(Comparator.comparingDouble(
                                                        (ServiceListing listing) -> getServiceAverageRating(
                                                                        listing.getId())))
                                        .toList();
                }

                return results;
        }

        private double getServiceAverageRating(Long serviceListingId) {
                Object[] summary = reviewRepository.getServiceRatingSummary(serviceListingId);

                if (summary == null || summary.length == 0) {
                        return 0.0;
                }

                // Handle a nested Object[] result
                Object result = summary[0];

                if (result instanceof Object[]) {
                        Object[] values = (Object[]) result;

                        if (values.length == 0 || values[0] == null) {
                                return 0.0;
                        }

                        result = values[0];
                }

                if (result instanceof Number) {
                        return ((Number) result).doubleValue();
                }

                return 0.0;
        }
}
