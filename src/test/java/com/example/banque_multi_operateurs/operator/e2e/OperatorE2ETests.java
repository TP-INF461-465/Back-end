package com.example.banque_multi_operateurs.operator.e2e;

import com.example.banque_multi_operateurs.IntegrationTest;
import com.example.banque_multi_operateurs.operator.application.ports.in.OperatorRepository;
import com.example.banque_multi_operateurs.operator.domaine.model.Operator;
import com.example.banque_multi_operateurs.operator.domaine.model.OperatorType;
import com.example.banque_multi_operateurs.operator.infrastructure.http.requests.CreateOperatorRequest;
import com.example.banque_multi_operateurs.operator.infrastructure.http.requests.UpdateOperatorRequest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class OperatorE2ETests extends IntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private OperatorRepository operatorRepository;

    @Test
    void shouldCreateOperatorAsAdmin() throws Exception {
        var request = new CreateOperatorRequest("BANK_A", "Bank A", "BANK",
                new BigDecimal("5000000"), BigDecimal.ZERO, new BigDecimal("0.0125"), new BigDecimal("0.02"), "01");

        this.mockMvc.perform(
                        post("/operators")
                                .header("Authorization", this.createAdminJWT())
                                .contentType(APPLICATION_JSON)
                                .content(this.objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isCreated());

        this.clearDatabase();
        var operator = this.operatorRepository.findByCode("BANK_A").orElseThrow();
        Assertions.assertEquals("Bank A", operator.getName());
        Assertions.assertEquals(OperatorType.BANK, operator.getType());
        Assertions.assertEquals("admin-id", operator.getCreatedBy());
        Assertions.assertEquals(0, new BigDecimal("0.0125").compareTo(operator.getWithdrawalRate()));
        Assertions.assertEquals("01", operator.getAccountPrefix());
    }

    @Test
    void shouldRejectUnknownType() throws Exception {
        var request = new CreateOperatorRequest("BANK_A", "Bank A", "SHOP",
                new BigDecimal("5000000"), BigDecimal.ZERO, new BigDecimal("0.0125"), new BigDecimal("0.02"), "01");

        var result = this.mockMvc.perform(
                        post("/operators")
                                .header("Authorization", this.createAdminJWT())
                                .contentType(APPLICATION_JSON)
                                .content(this.objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isBadRequest())
                .andReturn();

        var response = this.objectMapper.readValue(
                result.getResponse().getContentAsString(),
                InvalidRequestBody.class
        );

        Assertions.assertEquals(400, response.code());
        Assertions.assertEquals("must be BANK or MOBILE_MONEY", response.data().get("type"));
    }

    @Test
    void shouldRejectCreationWhenNotAdmin() throws Exception {
        var request = new CreateOperatorRequest("BANK_A", "Bank A", "BANK",
                new BigDecimal("5000000"), BigDecimal.ZERO, new BigDecimal("0.0125"), new BigDecimal("0.02"), "01");

        this.mockMvc.perform(
                        post("/operators")
                                .header("Authorization", this.createClientJWT())
                                .contentType(APPLICATION_JSON)
                                .content(this.objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isForbidden());

        this.mockMvc.perform(
                        post("/operators")
                                .contentType(APPLICATION_JSON)
                                .content(this.objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldGetOperatorAsAdmin() throws Exception {
        this.operatorRepository.save(operator("1", "BANK_A", "Bank A", OperatorType.BANK));

        var result = this.mockMvc.perform(
                        get("/operators/{id}", "1")
                                .header("Authorization", this.createAdminJWT())
                )
                .andExpect(status().isOk())
                .andReturn();

        var response = this.objectMapper.readValue(
                result.getResponse().getContentAsString(),
                OperatorResponseBody.class
        );

        Assertions.assertEquals(200, response.code());
        Assertions.assertEquals("Operator found", response.message());
        Assertions.assertEquals("1", response.data().id());
        Assertions.assertEquals("BANK_A", response.data().code());
        Assertions.assertEquals("Bank A", response.data().name());
        Assertions.assertEquals(OperatorType.BANK, response.data().type());
        Assertions.assertEquals("admin-id", response.data().createdBy());
    }

    @Test
    void shouldLetClientReadButNotWrite() throws Exception {
        this.operatorRepository.save(operator("1", "BANK_A", "Bank A", OperatorType.BANK));

        this.mockMvc.perform(
                        get("/operators")
                                .header("Authorization", this.createClientJWT())
                )
                .andExpect(status().isOk());

        this.mockMvc.perform(
                        delete("/operators/{id}", "1")
                                .header("Authorization", this.createClientJWT())
                )
                .andExpect(status().isForbidden());

        this.mockMvc.perform(get("/operators"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldGetOperatorsPageByPage() throws Exception {
        this.operatorRepository.save(operator("1", "BANK_A", "Bank A", OperatorType.BANK));
        this.operatorRepository.save(operator("2", "MOBILE_B", "Mobile B", OperatorType.MOBILE_MONEY));
        this.operatorRepository.save(operator("3", "BANK_C", "Bank C", OperatorType.BANK));

        var result = this.mockMvc.perform(
                        get("/operators")
                                .param("page", "1")
                                .param("size", "2")
                                .header("Authorization", this.createAdminJWT())
                )
                .andExpect(status().isOk())
                .andReturn();

        var response = this.objectMapper.readValue(
                result.getResponse().getContentAsString(),
                OperatorPageResponseBody.class
        );

        Assertions.assertEquals(200, response.code());
        Assertions.assertEquals(1, response.data().items().size());
        Assertions.assertEquals("BANK_C", response.data().items().getFirst().code());
        Assertions.assertEquals(1, response.data().page());
        Assertions.assertEquals(2, response.data().size());
        Assertions.assertEquals(3, response.data().total());
    }

    @Test
    void shouldUpdateOperatorAsAdmin() throws Exception {
        this.operatorRepository.save(operator("1", "BANK_A", "Bank A", OperatorType.BANK));
        var request = new UpdateOperatorRequest("New name",
                new BigDecimal("900000"), BigDecimal.ZERO, new BigDecimal("0.03"), new BigDecimal("0.04"));

        this.mockMvc.perform(
                        put("/operators/{id}", "1")
                                .header("Authorization", this.createAdminJWT())
                                .contentType(APPLICATION_JSON)
                                .content(this.objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isOk());

        this.clearDatabase();
        var operator = this.operatorRepository.findById("1").orElseThrow();
        Assertions.assertEquals("New name", operator.getName());
        Assertions.assertEquals(0, new BigDecimal("900000").compareTo(operator.getMaxAmount()));
        Assertions.assertEquals(0, new BigDecimal("0.04").compareTo(operator.getTransferRate()));
    }

    @Test
    void shouldDeleteOperatorAsAdmin() throws Exception {
        this.operatorRepository.save(operator("1", "BANK_A", "Bank A", OperatorType.BANK));

        this.mockMvc.perform(
                        delete("/operators/{id}", "1")
                                .header("Authorization", this.createAdminJWT())
                )
                .andExpect(status().isOk());

        this.clearDatabase();
        Assertions.assertTrue(this.operatorRepository.findById("1").isEmpty());
    }

    private Operator operator(String id, String code, String name, OperatorType type) {
        return new Operator(id, code, name, type, "admin-id",
                new BigDecimal("5000000"), BigDecimal.ZERO, new BigDecimal("0.01"), new BigDecimal("0.02"), "");
    }

    private record OperatorResponseBody(String message, int code, OperatorData data) {
    }

    private record OperatorData(String id, String code, String name, OperatorType type, String createdBy,
                                BigDecimal maxAmount, BigDecimal depositRate, BigDecimal withdrawalRate,
                                BigDecimal transferRate, String accountPrefix) {
    }

    private record OperatorPageResponseBody(String message, int code, OperatorPageData data) {
    }

    private record OperatorPageData(List<OperatorData> items, int page, int size, long total) {
    }

    private record InvalidRequestBody(String message, int code, Map<String, String> data) {
    }
}
