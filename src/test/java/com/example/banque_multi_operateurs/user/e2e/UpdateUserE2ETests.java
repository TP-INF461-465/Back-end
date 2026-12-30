package com.example.banque_multi_operateurs.user.e2e;

import com.example.banque_multi_operateurs.IntegrationTest;
import com.example.banque_multi_operateurs.user.infrastructure.http.requests.UpdateUserRequest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UpdateUserE2ETests extends IntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldUpdateUserAsClient() throws Exception {
        var request = new UpdateUserRequest(
                "Jack",
                "Smith",
                "jack.smith@example.com",
                "+237611111111"
        );

        var result = this.mockMvc.perform(
                        put("/users/{id}", "client-id")
                                .header("Authorization", this.createClientJWT())
                                .contentType(APPLICATION_JSON)
                                .content(this.objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isOk())
                .andReturn();

        var response = this.objectMapper.readValue(
                result.getResponse().getContentAsString(),
                ApiResponseBody.class
        );

        Assertions.assertEquals(200, response.code());
        Assertions.assertEquals("User updated", response.message());
        Assertions.assertEquals("client-id", response.data());

        this.clearDatabase();
        var user = this.userRepository.findById("client-id").orElseThrow();
        Assertions.assertEquals("Jack", user.getFirstName());
        Assertions.assertEquals("Smith", user.getLastName());
        Assertions.assertEquals("jack.smith@example.com", user.getEmail().value());
        Assertions.assertEquals("+237611111111", user.getPhoneNumber());
    }

    @Test
    void shouldUpdateUserAsAdmin() throws Exception {
        this.createClientJWT();

        var request = new UpdateUserRequest(
                "Jack",
                "Smith",
                "jack.smith@example.com",
                "+237611111111"
        );

        this.mockMvc.perform(
                        put("/users/{id}", "client-id")
                                .header("Authorization", this.createAdminJWT())
                                .contentType(APPLICATION_JSON)
                                .content(this.objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isOk());

        this.clearDatabase();
        var user = this.userRepository.findById("client-id").orElseThrow();
        Assertions.assertEquals("Jack", user.getFirstName());
    }

    @Test
    void shouldRejectInvalidRequest() throws Exception {
        var request = new UpdateUserRequest("", "Smith", "not-an-email", "abc");

        this.mockMvc.perform(
                        put("/users/{id}", "client-id")
                                .header("Authorization", this.createClientJWT())
                                .contentType(APPLICATION_JSON)
                                .content(this.objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectUnknownUser() throws Exception {
        var request = new UpdateUserRequest(
                "Jack",
                "Smith",
                "jack.smith@example.com",
                "+237611111111"
        );

        this.mockMvc.perform(
                        put("/users/{id}", "unknown")
                                .header("Authorization", this.createAdminJWT())
                                .contentType(APPLICATION_JSON)
                                .content(this.objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectEmailOfAnotherUser() throws Exception {
        this.createAdminJWT();

        var request = new UpdateUserRequest(
                "Jack",
                "Smith",
                ADMIN_EMAIL,
                "+237611111111"
        );

        this.mockMvc.perform(
                        put("/users/{id}", "client-id")
                                .header("Authorization", this.createClientJWT())
                                .contentType(APPLICATION_JSON)
                                .content(this.objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isBadRequest());
    }

    private record ApiResponseBody(String message, int code, String data) {
    }
}
