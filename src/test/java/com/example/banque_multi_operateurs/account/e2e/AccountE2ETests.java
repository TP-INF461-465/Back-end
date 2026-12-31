package com.example.banque_multi_operateurs.account.e2e;

import com.example.banque_multi_operateurs.IntegrationTest;
import com.example.banque_multi_operateurs.account.application.ports.in.AccountRepository;
import com.example.banque_multi_operateurs.account.domaine.model.Account;
import com.example.banque_multi_operateurs.account.infrastructure.http.requests.CreateAccountRequest;
import com.example.banque_multi_operateurs.operator.application.ports.in.OperatorRepository;
import com.example.banque_multi_operateurs.operator.domaine.model.Operator;
import com.example.banque_multi_operateurs.operator.domaine.model.OperatorType;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.List;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AccountE2ETests extends IntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private OperatorRepository operatorRepository;

    @Test
    void shouldCreateAccountForTheLoggedInUser() throws Exception {
        this.operatorRepository.save(new Operator("mobile-b", "MOBILE_B", "Mobile B", OperatorType.MOBILE_MONEY,
                "admin-id", new BigDecimal("500000"), BigDecimal.ZERO, new BigDecimal("0.02"),
                new BigDecimal("0.01"), "67"));
        var request = new CreateAccountRequest("677123456", "mobile-b", "XAF");

        this.mockMvc.perform(
                        post("/accounts")
                                .header("Authorization", this.createClientJWT())
                                .contentType(APPLICATION_JSON)
                                .content(this.objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isCreated());

        this.clearDatabase();
        var account = this.accountRepository.findByNumber("677123456").orElseThrow();
        Assertions.assertEquals("client-id", account.getUserId());
        Assertions.assertEquals("mobile-b", account.getOperatorId());
        Assertions.assertEquals(0, account.getBalance().signum());
    }

    @Test
    void shouldRejectCreationWhenNotLoggedIn() throws Exception {
        var request = new CreateAccountRequest("677123456", "mobile-b", "XAF");

        this.mockMvc.perform(
                        post("/accounts")
                                .contentType(APPLICATION_JSON)
                                .content(this.objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldGetOnlyMyAccounts() throws Exception {
        this.accountRepository.save(new Account("1", "677000001", "client-id", "mobile-b", "XAF", BigDecimal.ZERO));
        this.accountRepository.save(new Account("2", "677000002", "other-id", "mobile-b", "XAF", BigDecimal.ZERO));

        var result = this.mockMvc.perform(
                        get("/accounts")
                                .header("Authorization", this.createClientJWT())
                )
                .andExpect(status().isOk())
                .andReturn();

        var response = this.objectMapper.readValue(
                result.getResponse().getContentAsString(),
                AccountsResponseBody.class
        );

        Assertions.assertEquals(1, response.data().size());
        Assertions.assertEquals("677000001", response.data().getFirst().number());
    }

    @Test
    void shouldRejectAccountOfAnotherUser() throws Exception {
        this.accountRepository.save(new Account("2", "677000002", "other-id", "mobile-b", "XAF", BigDecimal.ZERO));

        this.mockMvc.perform(
                        get("/accounts/{id}", "2")
                                .header("Authorization", this.createClientJWT())
                )
                .andExpect(status().isForbidden());

        this.mockMvc.perform(
                        delete("/accounts/{id}", "2")
                                .header("Authorization", this.createClientJWT())
                )
                .andExpect(status().isForbidden());

        this.clearDatabase();
        Assertions.assertTrue(this.accountRepository.findById("2").isPresent());
    }

    @Test
    void shouldGetAnyAccountAsAdmin() throws Exception {
        this.accountRepository.save(new Account("2", "677000002", "other-id", "mobile-b", "XAF", BigDecimal.ZERO));

        var result = this.mockMvc.perform(
                        get("/accounts/{id}", "2")
                                .header("Authorization", this.createAdminJWT())
                )
                .andExpect(status().isOk())
                .andReturn();

        var response = this.objectMapper.readValue(
                result.getResponse().getContentAsString(),
                AccountResponseBody.class
        );

        Assertions.assertEquals("677000002", response.data().number());
        Assertions.assertEquals("other-id", response.data().userId());
    }

    @Test
    void shouldDeleteMyAccount() throws Exception {
        this.accountRepository.save(new Account("1", "677000001", "client-id", "mobile-b", "XAF", BigDecimal.ZERO));

        this.mockMvc.perform(
                        delete("/accounts/{id}", "1")
                                .header("Authorization", this.createClientJWT())
                )
                .andExpect(status().isOk());

        this.clearDatabase();
        Assertions.assertTrue(this.accountRepository.findById("1").isEmpty());
    }

    private record AccountResponseBody(String message, int code, AccountData data) {
    }

    private record AccountsResponseBody(String message, int code, List<AccountData> data) {
    }

    private record AccountData(String id, String number, String userId, String operatorId,
                               String currency, BigDecimal balance) {
    }
}
