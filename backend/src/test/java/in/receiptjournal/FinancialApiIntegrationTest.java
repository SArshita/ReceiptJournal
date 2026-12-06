package in.receiptjournal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.UUID;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class FinancialApiIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    @Test
    void loggedInUsersCanPostTransactionsAndSeeOnlyTheirOwnAccounts() throws Exception {
        JsonNode owner = register("owner-" + UUID.randomUUID() + "@example.in");
        JsonNode other = register("other-" + UUID.randomUUID() + "@example.in");
        String ownerToken = owner.path("accessToken").asText();
        String otherToken = other.path("accessToken").asText();

        mvc.perform(get("/api/categories").header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", is(32)));

        JsonNode account = json.readTree(createAccountResponse(ownerToken, "Everyday account")
                .getResponse().getContentAsString());
        UUID accountId = UUID.fromString(account.path("id").asText());

        mvc.perform(put("/api/accounts/{id}", accountId)
                        .header("Authorization", "Bearer " + otherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Changed account","type":"SAVINGS","currency":"INR","creditLimit":null}
                                """))
                .andExpect(status().isNotFound());

        mvc.perform(post("/api/transactions")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type":"EXPENSE","amount":"125.40","currency":"INR","title":"Lunch",
                                 "accountId":"%s","occurredAt":"%s"}
                                """.formatted(accountId, Instant.now().minusSeconds(3600))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount", is(125.4)));

        mvc.perform(get("/api/analytics/overview").header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expenses", is(125.4)));

        String currentMonth = YearMonth.now(ZoneId.of("Asia/Kolkata")).toString();
        mvc.perform(get("/api/analytics/overview")
                        .param("month", currentMonth)
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expenses", is(125.4)));
        mvc.perform(get("/api/analytics/overview")
                        .param("month", YearMonth.parse(currentMonth).minusMonths(1).toString())
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expenses", is(0)));

        mvc.perform(get("/api/accounts").header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", is(0)));
    }

    @Test
    void refreshTokensAreRotatedAndThePriorSecretCannotBeReused() throws Exception {
        JsonNode account = register("refresh-" + UUID.randomUUID() + "@example.in");
        MvcResult registration = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"SecurePassword123!"}
                                """.formatted(account.path("user").path("email").asText())))
                .andExpect(status().isOk()).andReturn();
        String originalCookie = cookieValue(registration.getResponse().getHeader("Set-Cookie"));

        MvcResult refreshed = mvc.perform(post("/api/auth/refresh").cookie(new jakarta.servlet.http.Cookie("RJ_REFRESH", originalCookie)))
                .andExpect(status().isOk()).andReturn();
        String rotatedCookie = cookieValue(refreshed.getResponse().getHeader("Set-Cookie"));
        org.junit.jupiter.api.Assertions.assertNotEquals(originalCookie, rotatedCookie);

        mvc.perform(post("/api/auth/refresh").cookie(new jakarta.servlet.http.Cookie("RJ_REFRESH", originalCookie)))
                .andExpect(status().isUnauthorized());
    }

    private JsonNode register(String email) throws Exception {
        MvcResult result = mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Journal Owner","email":"%s","password":"SecurePassword123!"}
                                """.formatted(email)))
                .andExpect(status().isOk()).andReturn();
        return json.readTree(result.getResponse().getContentAsString());
    }

    private MvcResult createAccountResponse(String token, String name) throws Exception {
        return mvc.perform(post("/api/accounts").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"%s","type":"SAVINGS","currency":"INR","openingBalance":"500.00"}
                                """.formatted(name)))
                .andExpect(status().isOk()).andReturn();
    }

    private static String cookieValue(String setCookie) {
        return setCookie.substring("RJ_REFRESH=".length(), setCookie.indexOf(';'));
    }
}
