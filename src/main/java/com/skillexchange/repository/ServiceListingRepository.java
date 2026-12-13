package com.skillexchange.repository;

import com.skillexchange.entity.ServiceListing;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServiceListingRepository
        extends JpaRepository<ServiceListing, Long> {

    List<ServiceListing> findByActiveTrue();

    List<ServiceListing> findByCategoryIgnoreCaseAndActiveTrue(String category);

    List<ServiceListing> findByProviderId(Long providerId);

    List<ServiceListing> findByTitleContainingIgnoreCaseAndActiveTrue(String title);

    List<ServiceListing> findByTitleContainingIgnoreCaseAndCategoryIgnoreCaseAndActiveTrue(String title,
            String category);

    List<ServiceListing> findByActiveTrueOrderByPriceAsc();

    List<ServiceListing> findByActiveTrueOrderByPriceDesc();

    long count();
}