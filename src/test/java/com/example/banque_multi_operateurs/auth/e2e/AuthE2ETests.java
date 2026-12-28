package com.example.banque_multi_operateurs.auth.e2e;

import com.example.banque_multi_operateurs.IntegrationTest;
import com.example.banque_multi_operateurs.auth.application.ports.in.OtpRepository;
import com.example.banque_multi_operateurs.auth.infrastructure.http.requests.CreateOtpRequest;
import com.example.banque_multi_operateurs.auth.infrastructure.http.requests.LoginRequest;
import com.example.banque_multi_operateurs.user.domaine.model.Role;
import com.example.banque_multi_operateurs.user.domaine.model.User;
import com.example.banque_multi_operateurs.user.domaine.valueObject.Email;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthE2ETests extends IntegrationTest {

    private static final String USER_ID = "auth-user-id";
    private static final String EMAIL = "auth@example.com";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private OtpRepository otpRepository;

    @BeforeEach
    void setUp() {
        this.userRepository.save(new User(USER_ID, "Marie", "Dupont", new Email(EMAIL), "+237600000000",
                this.passwordHasher.hash(PASSWORD), Role.CLIENT));
        this.clearDatabase();
    }

    @Test
    void shouldLoginWithPassword() throws Exception {
        var request = new LoginRequest(EMAIL, "PASSWORD", PASSWORD);

        var result = this.mockMvc.perform(
                        post("/auth/login")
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
        Assertions.assertEquals(USER_ID, this.jwtService.parse(response.data()).id());
    }

    @Test
    void shouldCreateOtpWithoutReturningCode() throws Exception {
        var request = new CreateOtpRequest(EMAIL);

        var result = this.mockMvc.perform(
                        post("/auth/otp")
                                .contentType(APPLICATION_JSON)
                                .content(this.objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isCreated())
                .andReturn();

        var response = this.objectMapper.readValue(
                result.getResponse().getContentAsString(),
                ApiResponseBody.class
        );

        Assertions.assertNull(response.data());
        Assertions.assertTrue(this.otpRepository.findLatestByUserId(USER_ID).isPresent());
    }

    @Test
    void shouldLoginWithOtp() throws Exception {
        this.mockMvc.perform(
                        post("/auth/otp")
                                .contentType(APPLICATION_JSON)
                                .content(this.objectMapper.writeValueAsString(new CreateOtpRequest(EMAIL)))
                )
                .andExpect(status().isCreated());
        this.clearDatabase();

        var code = this.otpRepository.findLatestByUserId(USER_ID).orElseThrow().getCode();
        var request = new LoginRequest(EMAIL, "OTP", code);

        var result = this.mockMvc.perform(
                        post("/auth/login")
                                .contentType(APPLICATION_JSON)
                                .content(this.objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isOk())
                .andReturn();

        var response = this.objectMapper.readValue(
                result.getResponse().getContentAsString(),
                ApiResponseBody.class
        );

        Assertions.assertEquals(USER_ID, this.jwtService.parse(response.data()).id());
    }

    @Test
    void shouldRejectWrongPassword() throws Exception {
        var request = new LoginRequest(EMAIL, "PASSWORD", "wrong-password");

        this.mockMvc.perform(
                        post("/auth/login")
                                .contentType(APPLICATION_JSON)
                                .content(this.objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectUnknownType() throws Exception {
        var request = new LoginRequest(EMAIL, "UNKNOWN", PASSWORD);

        this.mockMvc.perform(
                        post("/auth/login")
                                .contentType(APPLICATION_JSON)
                                .content(this.objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectInvalidRequest() throws Exception {
        var request = new LoginRequest("not-an-email", "PASSWORD", "");

        this.mockMvc.perform(
                        post("/auth/login")
                                .contentType(APPLICATION_JSON)
                                .content(this.objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isBadRequest());
    }

    private record ApiResponseBody(String message, int code, String data) {
    }
}
