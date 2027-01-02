package com.example.banque_multi_operateurs.user.e2e;

import com.example.banque_multi_operateurs.PostgreSQLTestConfiguration;
import com.example.banque_multi_operateurs.user.application.ports.in.UserRepository;
import com.example.banque_multi_operateurs.user.infrastructure.http.requests.CreateUserRequest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "twilio.account-sid=")
@AutoConfigureMockMvc(addFilters = false)
@Import(PostgreSQLTestConfiguration.class)
class CreateUserE2ETests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldCreateUser() throws Exception {
        var request = new CreateUserRequest(
                "John",
                "Doe",
                "john.doe@example.com",
                "+237600000000",
                "password"
        );

        var result = this.mockMvc.perform(
                        post("/users")
                                .contentType(APPLICATION_JSON)
                                .content(this.objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isCreated())
                .andReturn();

        var response = this.objectMapper.readValue(
                result.getResponse().getContentAsString(),
                ApiResponseBody.class
        );

        Assertions.assertEquals(201, response.code());
        Assertions.assertEquals("User created", response.message());
        Assertions.assertNotNull(response.data());

        var user = this.userRepository.findById(response.data()).orElseThrow();
        Assertions.assertEquals("john.doe@example.com", user.getEmail().value());
        Assertions.assertEquals("CLIENT", user.getRole().name());
    }

    @Test
    void shouldRejectInvalidRequest() throws Exception {
        var request = new CreateUserRequest("", "Doe", "not-an-email", "abc", "");

        this.mockMvc.perform(
                        post("/users")
                                .contentType(APPLICATION_JSON)
                                .content(this.objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectEmailAlreadyUsed() throws Exception {
        var request = new CreateUserRequest(
                "Jane",
                "Doe",
                "jane.doe@example.com",
                "+237600000001",
                "password"
        );

        this.mockMvc.perform(
                        post("/users")
                                .contentType(APPLICATION_JSON)
                                .content(this.objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isCreated());

        var result = this.mockMvc.perform(
                        post("/users")
                                .contentType(APPLICATION_JSON)
                                .content(this.objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isBadRequest())
                .andReturn();

        var response = this.objectMapper.readValue(
                result.getResponse().getContentAsString(),
                ApiResponseBody.class
        );

        Assertions.assertEquals(400, response.code());
        Assertions.assertEquals("Email already used: jane.doe@example.com", response.message());
    }

    private record ApiResponseBody(String message, int code, String data) {
    }
}
