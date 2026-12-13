package com.bookexchange.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:api-flow;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false",
        "app.jwt.secret=api-integration-test-secret-key-long-enough-123456",
        "ADMIN_EMAIL=admin@example.edu",
        "ADMIN_PASSWORD=admin-password-123",
        "ADMIN_NAME=Test Admin"
})
@AutoConfigureMockMvc
class BookExchangeApiIntegrationTest {
    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper mapper;

    @Test
    void studentsCanCompleteBorrowDonationAndExchangeFlowsWhileAdminRoutesStayProtected() throws Exception {
        String ownerToken = registerAndGetToken("Asha Owner", "asha-owner@example.edu");
        String borrowerToken = registerAndGetToken("Ravi Borrower", "ravi-borrower@example.edu");

        mvc.perform(get("/api/admin/dashboard").header("Authorization", bearer(ownerToken)))
                .andExpect(status().isForbidden());

        MvcResult created = mvc.perform(post("/api/books")
                        .header("Authorization", bearer(ownerToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Linear Algebra","author":"G. Author","subject":"Mathematics",
                                 "edition":"2nd","description":"Carefully used","condition":"GOOD",
                                 "listingType":"BORROW"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("AVAILABLE"))
                .andReturn();
        long bookId = mapper.readTree(created.getResponse().getContentAsString()).get("id").asLong();

        mvc.perform(get("/api/books").param("q", "linear").param("type", "BORROW"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(bookId));

        MvcResult requested = mvc.perform(post("/api/requests/books/{bookId}", bookId)
                        .header("Authorization", bearer(borrowerToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"requestType":"BORROW","expectedReturnDate":"%s"}
                                """.formatted(LocalDate.now().plusDays(14))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn();
        long requestId = mapper.readTree(requested.getResponse().getContentAsString()).get("id").asLong();

        mvc.perform(get("/api/notifications").header("Authorization", bearer(ownerToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].read").value(false));

        mvc.perform(put("/api/requests/{id}/approve", requestId).header("Authorization", bearer(ownerToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));

        mvc.perform(get("/api/books").param("q", "linear"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));

        mvc.perform(put("/api/requests/{id}/return", requestId).header("Authorization", bearer(borrowerToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RETURNED"));

        long donationBookId = createListing(ownerToken, "Calculus Notes", "DONATION");
        long donationRequestId = createRequest(borrowerToken, donationBookId, "{\"requestType\":\"DONATION\"}");
        mvc.perform(put("/api/requests/{id}/approve", donationRequestId).header("Authorization", bearer(ownerToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        long exchangeBookId = createListing(ownerToken, "Discrete Mathematics", "EXCHANGE");
        long offeredBookId = createListing(borrowerToken, "Data Structures", "EXCHANGE");
        long exchangeRequestId = createRequest(borrowerToken, exchangeBookId,
                "{\"requestType\":\"EXCHANGE\",\"offeredBookId\":" + offeredBookId + "}");
        mvc.perform(put("/api/requests/{id}/approve", exchangeRequestId).header("Authorization", bearer(ownerToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"admin@example.edu","password":"admin-password-123"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    private String registerAndGetToken(String name, String email) throws Exception {
        MvcResult result = mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"%s","email":"%s","password":"student-password-123"}
                                """.formatted(name, email)))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode response = mapper.readTree(result.getResponse().getContentAsString());
        return response.get("token").asText();
    }

    private long createListing(String token, String title, String listingType) throws Exception {
        MvcResult result = mvc.perform(post("/api/books")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"%s","author":"Student Author","subject":"Mathematics",
                                 "condition":"GOOD","listingType":"%s"}
                                """.formatted(title, listingType)))
                .andExpect(status().isOk())
                .andReturn();
        return mapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    private long createRequest(String token, long bookId, String requestBody) throws Exception {
        MvcResult result = mvc.perform(post("/api/requests/books/{bookId}", bookId)
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andReturn();
        return mapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    private String bearer(String token) { return "Bearer " + token; }
}
