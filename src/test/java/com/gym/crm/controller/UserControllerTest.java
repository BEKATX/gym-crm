package com.gym.crm.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gym.crm.dto.ChangePasswordRequest;
import com.gym.crm.facade.GymFacade;
import com.gym.crm.monitoring.MonitoringService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    private MockMvc mockMvc;

    @Mock private GymFacade gymFacade;
    @Mock private MonitoringService monitoringService; // Mocked

    @InjectMocks private UserController userController;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(userController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void testLogin() throws Exception {
        doNothing().when(monitoringService).incrementLoginAttempts();

        mockMvc.perform(get("/api/users/login")
                        .requestAttr("authenticatedUser", "John.Doe")
                        .requestAttr("authenticatedPass", "pass"))
                .andExpect(status().isOk());

        verify(monitoringService, times(1)).incrementLoginAttempts();
    }

    @Test
    void testChangePassword() throws Exception {
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setUsername("John.Doe");
        request.setOldPassword("oldPass");
        request.setNewPassword("newPass");

        doNothing().when(gymFacade).changeTraineePassword("John.Doe", "pass", "newPass");

        mockMvc.perform(put("/api/users/password")
                        .requestAttr("authenticatedUser", "John.Doe")
                        .requestAttr("authenticatedPass", "pass")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    void testChangePassword_SecurityException_ReturnsUnauthorized() throws Exception {
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setUsername("John.Doe");
        request.setOldPassword("oldPass");
        request.setNewPassword("newPass");

        doThrow(new SecurityException("Invalid credentials")).when(gymFacade)
                .changeTraineePassword("John.Doe", "pass", "newPass");

        mockMvc.perform(put("/api/users/password")
                        .requestAttr("authenticatedUser", "John.Doe")
                        .requestAttr("authenticatedPass", "pass")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Unauthorized"));
    }

    @Test
    void testChangePassword_IllegalArgumentException_ReturnsBadRequest() throws Exception {
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setUsername("John.Doe");
        request.setOldPassword("oldPass");
        request.setNewPassword("newPass");

        doThrow(new IllegalArgumentException("Validation error")).when(gymFacade)
                .changeTraineePassword("John.Doe", "pass", "newPass");

        mockMvc.perform(put("/api/users/password")
                        .requestAttr("authenticatedUser", "John.Doe")
                        .requestAttr("authenticatedPass", "pass")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Bad Request"));
    }
}