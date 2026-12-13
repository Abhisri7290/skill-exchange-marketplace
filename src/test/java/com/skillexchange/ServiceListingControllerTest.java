package com.skillexchange;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import java.util.HashSet;
import java.util.Set;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.hamcrest.Matchers.is;
import org.springframework.test.web.servlet.MvcResult;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertTrue;
@SpringBootTest
@AutoConfigureMockMvc
class ServiceListingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // 1. Get active service listings
    @Test
    void getActiveListingsShouldReturnOk() throws Exception {
        mockMvc.perform(get("/api/services")
                        .with(jwt()))
                .andExpect(status().isOk());
    }

    // 2. Get listings with pagination
    @Test
    void getActiveListingsWithPaginationShouldReturnOk() throws Exception {
        mockMvc.perform(get("/api/services")
                        .param("page", "0")
                        .param("size", "5")
                        .with(jwt()))
                .andExpect(status().isOk());
    }

    // 3. Reject a negative page number
    @Test
    void getActiveListingsWithNegativePageShouldReturnBadRequest()
            throws Exception {
        mockMvc.perform(get("/api/services")
                        .param("page", "-1")
                        .param("size", "5")
                        .with(jwt()))
                .andExpect(status().isBadRequest());
    }

    // 4. Reject an invalid page size
    @Test
    void getActiveListingsWithInvalidPageSizeShouldReturnBadRequest()
            throws Exception {
        mockMvc.perform(get("/api/services")
                        .param("page", "0")
                        .param("size", "101")
                        .with(jwt()))
                .andExpect(status().isBadRequest());
    }

    // 5. Reject an unsupported sort value
    @Test
    void getActiveListingsWithInvalidSortShouldReturnBadRequest()
            throws Exception {
        mockMvc.perform(get("/api/services")
                        .param("sort", "invalidSort")
                        .with(jwt()))
                .andExpect(status().isBadRequest());
    }

    // 6. Search listings by keyword
   @Test
void searchListingsByKeywordShouldReturnMatchingResults() throws Exception {

    String keyword = "Java";

    MvcResult result = mockMvc.perform(get("/api/services")
                    .param("keyword", keyword)
                    .with(jwt()))
            .andExpect(status().isOk())
            .andReturn();

    ObjectMapper objectMapper = new ObjectMapper();

    JsonNode content = objectMapper
            .readTree(result.getResponse().getContentAsString())
            .get("content");

    assertTrue(content.isArray(), "Content should be a JSON array");

    for (JsonNode listing : content) {
        assertTrue(
                listing.get("title").asText()
                        .toLowerCase()
                        .contains(keyword.toLowerCase()),
                "Every returned title should contain the search keyword"
        );
    }
}

    // 7. Filter listings by category
    @Test
void filterListingsByCategoryShouldReturnMatchingResults() throws Exception {

    MvcResult result = mockMvc.perform(get("/api/services")
                    .param("category", "Education")
                    .with(jwt()))
            .andExpect(status().isOk())
            .andReturn();

    ObjectMapper objectMapper = new ObjectMapper();

    JsonNode content = objectMapper
            .readTree(result.getResponse().getContentAsString())
            .get("content");

    assertTrue(content.isArray(), "Content should be a JSON array");

    for (JsonNode listing : content) {
        assertEquals(
                "Education",
                listing.get("category").asText(),
                "Every returned listing should match the requested category"
        );
    }
}

    // 8. Search by keyword and category together
    @Test
    void searchListingsByKeywordAndCategoryShouldReturnOk()
            throws Exception {
        mockMvc.perform(get("/api/services")
                        .param("keyword", "Java")
                        .param("category", "Education")
                        .with(jwt()))
                .andExpect(status().isOk());
    }

    // 9. Sort listings by ascending price
   @Test
void getActiveListingsSortedByPriceDescendingShouldReturnOrderedResults()
        throws Exception {

    MvcResult result = mockMvc.perform(get("/api/services")
                    .param("sort", "priceDesc")
                    .with(jwt()))
            .andExpect(status().isOk())
            .andReturn();

    ObjectMapper objectMapper = new ObjectMapper();

    JsonNode content = objectMapper
            .readTree(result.getResponse().getContentAsString())
            .get("content");

    assertTrue(content.isArray(), "Content should be a JSON array");

    for (int i = 0; i < content.size() - 1; i++) {
        BigDecimal currentPrice =
                content.get(i).get("price").decimalValue();

        BigDecimal nextPrice =
                content.get(i + 1).get("price").decimalValue();

        assertTrue(
                currentPrice.compareTo(nextPrice) >= 0,
                "Listings should be sorted by descending price"
        );
    }
}
    // 10. Sort listings by descending price
    @Test
    void getActiveListingsSortedByPriceDescendingShouldReturnOk()
            throws Exception {
        mockMvc.perform(get("/api/services")
                        .param("sort", "priceDesc")
                        .with(jwt()))
                .andExpect(status().isOk());
    }

    // 11. Search with no matching results
    @Test
    void searchListingsWithNoMatchesShouldReturnOk()
            throws Exception {
        mockMvc.perform(get("/api/services")
                        .param("keyword", "NoSuchServiceXYZ123")
                        .with(jwt()))
                .andExpect(status().isOk());
    }

    // 12. Request a page beyond the available results
    @Test
    void getListingsBeyondAvailablePagesShouldReturnOk()
            throws Exception {
        mockMvc.perform(get("/api/services")
                        .param("page", "100")
                        .param("size", "5")
                        .with(jwt()))
                .andExpect(status().isOk());
    }

    // 13. Reject a zero page size
    @Test
    void getActiveListingsWithZeroPageSizeShouldReturnBadRequest()
            throws Exception {
        mockMvc.perform(get("/api/services")
                        .param("page", "0")
                        .param("size", "0")
                        .with(jwt()))
                .andExpect(status().isBadRequest());
    }

    // 14. Reject a negative page size
    @Test
    void getActiveListingsWithNegativePageSizeShouldReturnBadRequest()
            throws Exception {
        mockMvc.perform(get("/api/services")
                        .param("page", "0")
                        .param("size", "-1")
                        .with(jwt()))
                .andExpect(status().isBadRequest());
    }

    // 15. Search, sort, and paginate together
    @Test
    void searchSortAndPaginateListingsShouldReturnOk()
            throws Exception {
        mockMvc.perform(get("/api/services")
                        .param("keyword", "Java")
                        .param("category", "Education")
                        .param("sort", "priceAsc")
                        .param("page", "0")
                        .param("size", "5")
                        .with(jwt()))
                .andExpect(status().isOk());
    }
    // 16. Verify the response contains pagination metadata
@Test
void getActiveListingsShouldContainPaginationMetadata() throws Exception {
    mockMvc.perform(get("/api/services")
                    .param("page", "0")
                    .param("size", "5")
                    .with(jwt()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content").isArray())
            .andExpect(jsonPath("$.currentPage", is(0)))
            .andExpect(jsonPath("$.pageSize", is(5)))
            .andExpect(jsonPath("$.totalElements").exists())
            .andExpect(jsonPath("$.totalPages").exists())
            .andExpect(jsonPath("$.hasNext").exists())
            .andExpect(jsonPath("$.hasPrevious").exists());
}

// 17. Verify the active listing has the expected details
@Test
void getActiveListingsShouldContainExpectedListingDetails() throws Exception {
    mockMvc.perform(get("/api/services")
                    .param("keyword", "Java")
                    .with(jwt()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content").isArray())
            .andExpect(jsonPath("$.content[0].title").value("Java Programming Tutoring"))
            .andExpect(jsonPath("$.content[0].category").value("Education"))
            .andExpect(jsonPath("$.content[0].active").value(true));
}

// 18. Verify an unmatched search returns an empty content array
@Test
void searchWithNoMatchesShouldReturnEmptyContent() throws Exception {
    mockMvc.perform(get("/api/services")
                    .param("keyword", "NoSuchServiceXYZ123")
                    .with(jwt()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content").isArray())
            .andExpect(jsonPath("$.content").isEmpty())
            .andExpect(jsonPath("$.totalElements", is(0)))
            .andExpect(jsonPath("$.totalPages", is(0)));
}

// 19. Verify pagination returns the requested page and size
@Test
void getActiveListingsShouldReturnRequestedPageAndSize() throws Exception {
    mockMvc.perform(get("/api/services")
                    .param("page", "0")
                    .param("size", "1")
                    .with(jwt()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.currentPage", is(0)))
            .andExpect(jsonPath("$.pageSize", is(1)))
            .andExpect(jsonPath("$.content.length()", is(1)));
    }
        // 20. Verify price-ascending results are ordered correctly
@Test
void getActiveListingsSortedByPriceAscendingShouldReturnOrderedResults()
        throws Exception {

    MvcResult result = mockMvc.perform(get("/api/services")
                    .param("sort", "priceAsc")
                    .with(jwt()))
            .andExpect(status().isOk())
            .andReturn();

    ObjectMapper objectMapper = new ObjectMapper();

    JsonNode content = objectMapper
            .readTree(result.getResponse().getContentAsString())
            .get("content");

    assertTrue(content.isArray(), "Content should be a JSON array");

    for (int i = 0; i < content.size() - 1; i++) {
        BigDecimal currentPrice =
                content.get(i).get("price").decimalValue();

        BigDecimal nextPrice =
                content.get(i + 1).get("price").decimalValue();

        assertTrue(
                currentPrice.compareTo(nextPrice) <= 0,
                "Listings should be sorted by ascending price"
        );
    }
}

// 21. Verify inactive listings are excluded from search results
@Test
void getActiveListingsShouldExcludeInactiveListings() throws Exception {

    MvcResult result = mockMvc.perform(get("/api/services")
                    .with(jwt()))
            .andExpect(status().isOk())
            .andReturn();

    ObjectMapper objectMapper = new ObjectMapper();

    JsonNode content = objectMapper
            .readTree(result.getResponse().getContentAsString())
            .get("content");

    assertTrue(content.isArray(), "Content should be a JSON array");

    for (JsonNode listing : content) {
        assertTrue(
                listing.get("active").asBoolean(),
                "Inactive listings must not appear in the results"
        );
    }
}
    @Test
void getActiveListingsShouldReturnCorrectPaginationMetadata()
        throws Exception {

    MvcResult result = mockMvc.perform(get("/api/services")
                    .param("page", "0")
                    .param("size", "1")
                    .with(jwt()))
            .andExpect(status().isOk())
            .andReturn();

    ObjectMapper objectMapper = new ObjectMapper();

    JsonNode response = objectMapper.readTree(
            result.getResponse().getContentAsString()
    );

    JsonNode content = response.get("content");
    int pageSize = response.get("pageSize").asInt();
    long totalElements = response.get("totalElements").asLong();
    int totalPages = response.get("totalPages").asInt();

    assertEquals(0, response.get("currentPage").asInt());
    assertEquals(1, pageSize);
    assertTrue(content.isArray());
    assertTrue(content.size() <= pageSize);

    int expectedTotalPages = (int) Math.ceil(
            (double) totalElements / pageSize
    );

    assertEquals(expectedTotalPages, totalPages);
    }
        @Test
void consecutivePagesShouldNotContainDuplicateListingIds()
        throws Exception {

    ObjectMapper objectMapper = new ObjectMapper();

    MvcResult firstPageResult = mockMvc.perform(get("/api/services")
                    .param("page", "0")
                    .param("size", "1")
                    .with(jwt()))
            .andExpect(status().isOk())
            .andReturn();

    MvcResult secondPageResult = mockMvc.perform(get("/api/services")
                    .param("page", "1")
                    .param("size", "1")
                    .with(jwt()))
            .andExpect(status().isOk())
            .andReturn();

    JsonNode firstContent = objectMapper
            .readTree(firstPageResult.getResponse().getContentAsString())
            .get("content");

    JsonNode secondContent = objectMapper
            .readTree(secondPageResult.getResponse().getContentAsString())
            .get("content");

    if (!firstContent.isEmpty() && !secondContent.isEmpty()) {
        Set<Long> firstPageIds = new HashSet<>();

        for (JsonNode listing : firstContent) {
            firstPageIds.add(listing.get("id").asLong());
        }

        for (JsonNode listing : secondContent) {
            assertEquals(
                    false,
                    firstPageIds.contains(listing.get("id").asLong()),
                    "A listing should not appear on both pages"
            );
        }
    }
}
        @Test
void getActiveListingsShouldIncludeRatingSummary() throws Exception {
    mockMvc.perform(get("/api/services")
                    .with(jwt()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content").isArray())
            .andExpect(jsonPath("$.content[0].averageRating").exists())
            .andExpect(jsonPath("$.content[0].totalReviews").exists());
}
}