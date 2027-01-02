package com.example.banque_multi_operateurs.transaction.e2e;

import com.example.banque_multi_operateurs.IntegrationTest;
import com.example.banque_multi_operateurs.account.application.ports.in.AccountRepository;
import com.example.banque_multi_operateurs.account.domaine.model.Account;
import com.example.banque_multi_operateurs.operator.application.ports.in.OperatorRepository;
import com.example.banque_multi_operateurs.operator.domaine.model.Operator;
import com.example.banque_multi_operateurs.operator.domaine.model.OperatorType;
import com.example.banque_multi_operateurs.transaction.application.ports.in.TransactionRepository;
import com.example.banque_multi_operateurs.transaction.domaine.model.TransactionStatus;
import com.example.banque_multi_operateurs.transaction.infrastructure.http.requests.CreateTransactionRequest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.List;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class TransactionE2ETests extends IntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private OperatorRepository operatorRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @BeforeEach
    void setUp() {
        this.operatorRepository.save(new Operator("bank-a", "BANK_A", "Bank A", OperatorType.BANK, "admin-id",
                new BigDecimal("5000000"), BigDecimal.ZERO, new BigDecimal("0.01"), new BigDecimal("0.02"), "01"));
        this.accountRepository.save(new Account(
                "mine", "0100000001", "client-id", "bank-a", "XAF", new BigDecimal("50000")));
        this.accountRepository.save(new Account(
                "other", "0100000002", "other-id", "bank-a", "XAF", BigDecimal.ZERO));
    }

    @Test
    void shouldTransferMoney() throws Exception {
        var request = new CreateTransactionRequest("TRANSFER", "mine", "other", new BigDecimal("10000"));

        var result = this.mockMvc.perform(
                        post("/transactions")
                                .header("Authorization", this.createClientJWT())
                                .contentType(APPLICATION_JSON)
                                .content(this.objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isCreated())
                .andReturn();

        var response = this.objectMapper.readValue(
                result.getResponse().getContentAsString(),
                TransactionResponseBody.class
        );
        Assertions.assertEquals(TransactionStatus.COMPLETED, response.data().status());

        this.clearDatabase();
        var transaction = this.transactionRepository.findById(response.data().id()).orElseThrow();
        Assertions.assertEquals(TransactionStatus.COMPLETED, transaction.getStatus());
        Assertions.assertEquals(0, new BigDecimal("200").compareTo(transaction.getTotalFees()));
        Assertions.assertEquals(0, new BigDecimal("39800").compareTo(
                this.accountRepository.findById("mine").orElseThrow().getBalance()));
        Assertions.assertEquals(0, new BigDecimal("10000").compareTo(
                this.accountRepository.findById("other").orElseThrow().getBalance()));
    }

    @Test
    void shouldTransferMoneyToAnotherOperator() throws Exception {
        this.operatorRepository.save(new Operator("mobile-a", "MOBILE_A", "Mobile A", OperatorType.MOBILE_MONEY,
                "admin-id", new BigDecimal("1000000"), BigDecimal.ZERO, new BigDecimal("0.01"),
                new BigDecimal("0.01"), "67"));
        this.accountRepository.save(new Account(
                "mobile", "670000001", "other-id", "mobile-a", "XAF", BigDecimal.ZERO));
        var request = new CreateTransactionRequest("TRANSFER", "mine", "mobile", new BigDecimal("10000"));

        var result = this.mockMvc.perform(
                        post("/transactions")
                                .header("Authorization", this.createClientJWT())
                                .contentType(APPLICATION_JSON)
                                .content(this.objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isCreated())
                .andReturn();

        var response = this.objectMapper.readValue(
                result.getResponse().getContentAsString(),
                TransactionResponseBody.class
        );
        Assertions.assertEquals(TransactionStatus.COMPLETED, response.data().status());

        this.clearDatabase();
        Assertions.assertEquals(0, new BigDecimal("39800").compareTo(
                this.accountRepository.findById("mine").orElseThrow().getBalance()));
        Assertions.assertEquals(0, new BigDecimal("10000").compareTo(
                this.accountRepository.findById("mobile").orElseThrow().getBalance()));
    }

    @Test
    void shouldKeepAFailedTransactionWhenTheBalanceIsTooLow() throws Exception {
        var request = new CreateTransactionRequest("TRANSFER", "mine", "other", new BigDecimal("50000"));

        this.mockMvc.perform(
                        post("/transactions")
                                .header("Authorization", this.createClientJWT())
                                .contentType(APPLICATION_JSON)
                                .content(this.objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isCreated());

        this.clearDatabase();
        Assertions.assertEquals(1, this.transactionRepository.findByStatus(TransactionStatus.FAILED).size());
        Assertions.assertEquals(0, new BigDecimal("50000").compareTo(
                this.accountRepository.findById("mine").orElseThrow().getBalance()));
    }

    @Test
    void shouldRejectTransferFromTheAccountOfAnotherUser() throws Exception {
        var request = new CreateTransactionRequest("TRANSFER", "other", "mine", new BigDecimal("10000"));

        this.mockMvc.perform(
                        post("/transactions")
                                .header("Authorization", this.createClientJWT())
                                .contentType(APPLICATION_JSON)
                                .content(this.objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldLetOnlyAdminDeposit() throws Exception {
        var request = new CreateTransactionRequest("DEPOSIT", null, "mine", new BigDecimal("1000"));

        this.mockMvc.perform(
                        post("/transactions")
                                .header("Authorization", this.createClientJWT())
                                .contentType(APPLICATION_JSON)
                                .content(this.objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isForbidden());

        this.mockMvc.perform(
                        post("/transactions")
                                .header("Authorization", this.createAdminJWT())
                                .contentType(APPLICATION_JSON)
                                .content(this.objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isCreated());

        this.clearDatabase();
        Assertions.assertEquals(0, new BigDecimal("51000").compareTo(
                this.accountRepository.findById("mine").orElseThrow().getBalance()));
    }

    @Test
    void shouldGetTheHistoryOfMyAccountOnly() throws Exception {
        var request = new CreateTransactionRequest("TRANSFER", "mine", "other", new BigDecimal("10000"));
        this.mockMvc.perform(
                        post("/transactions")
                                .header("Authorization", this.createClientJWT())
                                .contentType(APPLICATION_JSON)
                                .content(this.objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isCreated());

        var result = this.mockMvc.perform(
                        get("/transactions")
                                .param("accountId", "mine")
                                .header("Authorization", this.createClientJWT())
                )
                .andExpect(status().isOk())
                .andReturn();

        var response = this.objectMapper.readValue(
                result.getResponse().getContentAsString(),
                TransactionsResponseBody.class
        );
        Assertions.assertEquals(1, response.data().size());
        Assertions.assertEquals("other", response.data().getFirst().destinationAccountId());

        this.mockMvc.perform(
                        get("/transactions")
                                .param("accountId", "other")
                                .header("Authorization", this.createClientJWT())
                )
                .andExpect(status().isForbidden());
    }

    private record TransactionResponseBody(String message, int code, TransactionData data) {
    }

    private record TransactionsResponseBody(String message, int code, List<TransactionData> data) {
    }

    private record TransactionData(String id, String type, String sourceAccountId, String destinationAccountId,
                                   BigDecimal amount, String currency, BigDecimal totalFees,
                                   TransactionStatus status, String createdAt) {
    }
}
