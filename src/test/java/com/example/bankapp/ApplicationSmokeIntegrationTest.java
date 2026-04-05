package com.example.bankapp;

import com.example.bankapp.feature.card.repository.CardRepository;
import com.example.bankapp.feature.transfer.repository.TransferRepository;
import com.example.bankapp.feature.user.entity.Role;
import com.example.bankapp.feature.user.entity.User;
import com.example.bankapp.feature.user.repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApplicationSmokeIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CardRepository cardRepository;

    @Autowired
    private TransferRepository transferRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User regularUser;

    @BeforeEach
    void setUp() {
        transferRepository.deleteAll();
        cardRepository.deleteAll();
        userRepository.deleteAll();

        userRepository.save(User.builder()
                .email("smoke.admin@bank.local")
                .password(passwordEncoder.encode("password"))
                .fullName("Smoke Admin")
                .role(Role.ROLE_ADMIN)
                .active(true)
                .createdAt(Instant.now())
                .build());

        regularUser = userRepository.save(User.builder()
                .email("smoke.user@bank.local")
                .password(passwordEncoder.encode("password"))
                .fullName("Smoke User")
                .role(Role.ROLE_USER)
                .active(true)
                .createdAt(Instant.now())
                .build());
    }

    @Test
    void shouldRunSmokeFlowAcrossAllMainFeatures() throws Exception {
        String adminToken = loginAndGetToken("smoke.admin@bank.local", "password");
        String userToken = loginAndGetToken("smoke.user@bank.local", "password");

        mockMvc.perform(get("/api/v1/users/me")
                .header(HttpHeaders.AUTHORIZATION, bearer(userToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("smoke.user@bank.local"))
                .andExpect(jsonPath("$.role").value("ROLE_USER"));

        mockMvc.perform(get("/api/v1/users")
                .param("fullName", "Smoke")
                .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].email").exists());

        Long sourceCardId = createCard(adminToken, "1111222233334444", LocalDate.now().plusYears(3), 1000.00);
        Long targetCardId = createCard(adminToken, "5555666677778888", LocalDate.now().plusYears(4), 300.00);

        mockMvc.perform(get("/api/v1/cards/me")
                .param("status", "ACTIVE")
                .param("page", "0")
                .param("size", "10")
                .header(HttpHeaders.AUTHORIZATION, bearer(userToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].status").value("ACTIVE"))
                .andExpect(
                        jsonPath("$.content[0].cardNumber").value(org.hamcrest.Matchers.startsWith("**** **** **** ")));

        mockMvc.perform(get("/api/v1/cards")
                .param("ownerName", "Smoke User")
                .param("status", "ACTIVE")
                .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].ownerName").value("Smoke User"));

        String transferPayload = objectMapper.writeValueAsString(Map.of(
                "sourceCardId", sourceCardId,
                "targetCardId", targetCardId,
                "amount", 150.00));

        mockMvc.perform(post("/api/v1/transfers")
                .header(HttpHeaders.AUTHORIZATION, bearer(userToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(transferPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.sourceCardId").value(sourceCardId))
                .andExpect(jsonPath("$.targetCardId").value(targetCardId));

        String updateStatusPayload = objectMapper.writeValueAsString(Map.of("status", "BLOCKED"));

        mockMvc.perform(patch("/api/v1/cards/{cardId}/status", targetCardId)
                .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(updateStatusPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("BLOCKED"))
                .andExpect(jsonPath("$.id").value(targetCardId));

        mockMvc.perform(get("/api/v1/cards")
                .param("ownerName", "Smoke User")
                .param("status", "BLOCKED")
                .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(targetCardId));
    }

    private Long createCard(String adminToken, String cardNumber, LocalDate expiryDate, double initialBalance)
            throws Exception {
        String payload = objectMapper.writeValueAsString(Map.of(
                "cardNumber", cardNumber,
                "expiryDate", expiryDate.toString(),
                "initialBalance", initialBalance,
                "ownerId", regularUser.getId()));

        MvcResult result = mockMvc.perform(post("/api/v1/cards")
                .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cardNumber").value(org.hamcrest.Matchers.startsWith("**** **** **** ")))
                .andReturn();

        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        return body.get("id").asLong();
    }

    private String loginAndGetToken(String email, String password) throws Exception {
        String payload = objectMapper.writeValueAsString(Map.of(
                "email", email,
                "password", password));

        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists())
                .andReturn();

        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        return body.get("accessToken").asText();
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }
}
