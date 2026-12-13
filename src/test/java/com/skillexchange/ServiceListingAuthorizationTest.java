package com.skillexchange;

import com.skillexchange.entity.Role;
import com.skillexchange.entity.ServiceListing;
import com.skillexchange.entity.User;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ServiceListingAuthorizationTest {

        private static final String CUSTOMER_EMAIL = "demo@example.com";
        private static final String PROVIDER_EMAIL = "provider@example.com";

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private UserRepository userRepository;

        @Autowired
        private ServiceListingRepository serviceListingRepository;

        private static final String CREATE_REQUEST = """
                        {
                          "title": "Test Java Tutoring",
                          "description": "Learn Java programming",
                          "category": "Education",
                          "price": 500.00
                        }
                        """;

        private static final String UPDATE_REQUEST = """
                        {
                          "title": "Updated Java Tutoring",
                          "description": "Updated Java programming description",
                          "category": "Education",
                          "price": 600.00
                        }
                        """;

        private JwtRequestPostProcessor authenticatedAs(String email) {
                return jwt().jwt(token -> token.subject(email));
        }

        private User getCustomer() {
                return userRepository.findByEmail(CUSTOMER_EMAIL)
                                .orElseThrow(() -> new AssertionError(
                                                "Test customer not found: " + CUSTOMER_EMAIL));
        }

        private User getProvider() {
                return userRepository.findByEmail(PROVIDER_EMAIL)
                                .orElseThrow(() -> new AssertionError(
                                                "Test provider not found: " + PROVIDER_EMAIL));
        }

        private ServiceListing createTestListing(User provider, String title) {
                ServiceListing listing = new ServiceListing();
                listing.setTitle(title);
                listing.setDescription("Test service description");
                listing.setCategory("Testing");
                listing.setPrice(new BigDecimal("250.00"));
                listing.setProvider(provider);
                listing.setActive(true);

                return serviceListingRepository.saveAndFlush(listing);
        }

        // 1. Authentication checks

        @Test
        void createListingWithoutAuthenticationShouldBeRejected()
                        throws Exception {
                mockMvc.perform(post("/api/services")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(CREATE_REQUEST))
                                .andExpect(status().isUnauthorized());
        }

        @Test
        void updateListingWithoutAuthenticationShouldBeRejected()
                        throws Exception {
                ServiceListing listing = createTestListing(getProvider(), "Authentication test");

                mockMvc.perform(put("/api/services/" + listing.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(UPDATE_REQUEST))
                                .andExpect(status().isUnauthorized());
        }

        @Test
        void deactivateListingWithoutAuthenticationShouldBeRejected()
                        throws Exception {
                ServiceListing listing = createTestListing(getProvider(), "Deactivation auth test");

                mockMvc.perform(patch("/api/services/"
                                + listing.getId() + "/deactivate"))
                                .andExpect(status().isUnauthorized());
        }

        // 2. Creating listings

        @Test
        void providerCanCreateListing()
                        throws Exception {
                mockMvc.perform(post("/api/services")
                                .with(authenticatedAs(PROVIDER_EMAIL))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(CREATE_REQUEST))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.message")
                                                .value("Service listing created successfully"))
                                .andExpect(jsonPath("$.title")
                                                .value("Test Java Tutoring"))
                                .andExpect(jsonPath("$.active").value(true));
        }

        @Test
        void customerCannotCreateListing()
                        throws Exception {
                mockMvc.perform(post("/api/services")
                                .with(authenticatedAs(CUSTOMER_EMAIL))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(CREATE_REQUEST))
                                .andExpect(status().isForbidden())
                                .andExpect(jsonPath("$.error")
                                                .value("Only providers can create service listings"));
        }

        // 3. Updating listings

        @Test
        void providerCanUpdateOwnListing()
                        throws Exception {
                ServiceListing listing = createTestListing(getProvider(), "Original listing");

                mockMvc.perform(put("/api/services/" + listing.getId())
                                .with(authenticatedAs(PROVIDER_EMAIL))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(UPDATE_REQUEST))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.message")
                                                .value("Service listing updated successfully"))
                                .andExpect(jsonPath("$.title")
                                                .value("Updated Java Tutoring"))
                                .andExpect(jsonPath("$.price").value(600.00));
        }

        @Test
        void customerCannotUpdateListing()
                        throws Exception {
                ServiceListing listing = createTestListing(getProvider(), "Customer update test");

                mockMvc.perform(put("/api/services/" + listing.getId())
                                .with(authenticatedAs(CUSTOMER_EMAIL))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(UPDATE_REQUEST))
                                .andExpect(status().isForbidden())
                                .andExpect(jsonPath("$.error")
                                                .value("Only providers can update service listings"));
        }

        @Test
        void providerCannotUpdateAnotherProvidersListing()
                        throws Exception {
                User anotherProvider = new User();
                anotherProvider.setFullName("Authorization Test Provider");
                anotherProvider.setEmail("authorization-provider-test@example.com");
                anotherProvider.setPasswordHash("test-password");
                anotherProvider.setRole(Role.PROVIDER);
                userRepository.saveAndFlush(anotherProvider);

                ServiceListing listing = createTestListing(getProvider(), "Protected listing");

                mockMvc.perform(put("/api/services/" + listing.getId())
                                .with(authenticatedAs(
                                                "authorization-provider-test@example.com"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(UPDATE_REQUEST))
                                .andExpect(status().isForbidden())
                                .andExpect(jsonPath("$.error")
                                                .value("You can only update your own service listings"));
        }

        @Test
        void updateNonexistentListingShouldReturnBadRequest()
                        throws Exception {
                mockMvc.perform(put("/api/services/999999")
                                .with(authenticatedAs(PROVIDER_EMAIL))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(UPDATE_REQUEST))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.error")
                                                .value("Service listing not found"));
        }

        // 4. Deactivating listings

        @Test
        void providerCanDeactivateOwnListing()
                        throws Exception {
                ServiceListing listing = createTestListing(getProvider(), "Deactivate own listing");

                mockMvc.perform(patch("/api/services/"
                                + listing.getId() + "/deactivate")
                                .with(authenticatedAs(PROVIDER_EMAIL)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.message")
                                                .value("Service listing deactivated successfully"))
                                .andExpect(jsonPath("$.active").value(false));
        }

        @Test
        void customerCannotDeactivateListing()
                        throws Exception {
                ServiceListing listing = createTestListing(getProvider(), "Customer deactivation test");

                mockMvc.perform(patch("/api/services/"
                                + listing.getId() + "/deactivate")
                                .with(authenticatedAs(CUSTOMER_EMAIL)))
                                .andExpect(status().isForbidden())
                                .andExpect(jsonPath("$.error")
                                                .value("Only providers can deactivate service listings"));
        }

        @Test
        void providerCannotDeactivateAnotherProvidersListing()
                        throws Exception {
                User anotherProvider = new User();
                anotherProvider.setFullName("Second Authorization Provider");
                anotherProvider.setEmail("authorization-provider-2@example.com");
                anotherProvider.setPasswordHash("test-password");
                anotherProvider.setRole(Role.PROVIDER);
                userRepository.saveAndFlush(anotherProvider);

                ServiceListing listing = createTestListing(getProvider(), "Protected listing");

                mockMvc.perform(patch("/api/services/"
                                + listing.getId() + "/deactivate")
                                .with(authenticatedAs(
                                                "authorization-provider-2@example.com")))
                                .andExpect(status().isForbidden())
                                .andExpect(jsonPath("$.error")
                                                .value("You can only deactivate your own service listings"));
        }

        @Test
        void deactivateNonexistentListingShouldReturnBadRequest()
                        throws Exception {
                mockMvc.perform(patch("/api/services/999999/deactivate")
                                .with(authenticatedAs(PROVIDER_EMAIL)))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.error")
                                                .value("Service listing not found"));
        }
}
