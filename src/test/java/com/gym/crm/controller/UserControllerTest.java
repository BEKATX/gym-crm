package com.gym.crm.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gym.crm.dto.ChangePasswordRequest;
import com.gym.crm.dto.LoginRequest;
import com.gym.crm.dto.RegistrationResponse;
import com.gym.crm.facade.GymFacade;
import com.gym.crm.monitoring.MonitoringService;
import com.gym.crm.security.JwtTokenUtil;
import com.gym.crm.security.LoginAttemptService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    private MockMvc mockMvc;

    @Mock private GymFacade gymFacade;
    @Mock private MonitoringService monitoringService;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private JwtTokenUtil jwtTokenUtil;
    @Mock private LoginAttemptService loginAttemptService;

    @InjectMocks private UserController userController;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(userController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void testLogin_Success() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setUsername("John.Doe");
        request.setPassword("pass");

        when(loginAttemptService.isBlocked("John.Doe")).thenReturn(false);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(null);
        when(jwtTokenUtil.generateToken("John.Doe")).thenReturn("fakeToken");
        doNothing().when(monitoringService).incrementLoginAttempts();

        mockMvc.perform(post("/api/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("John.Doe"))
                .andExpect(jsonPath("$.password").value("fakeToken"));
    }

    private void mockSecurityContext() {
        // Mocks Security Context to resolve NPE
        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("John.Doe");
        SecurityContextHolder.setContext(securityContext);
    }

    @Test
    void testChangePassword() throws Exception {
        mockSecurityContext();

        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setUsername("John.Doe");
        request.setOldPassword("oldPass");
        request.setNewPassword("newPass");

        doNothing().when(gymFacade).changeTraineePassword("John.Doe", "newPass"); // Fixed to 2 params

        mockMvc.perform(put("/api/users/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    void testChangePassword_SecurityException_ReturnsUnauthorized() throws Exception {
        mockSecurityContext();

        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setUsername("John.Doe");
        request.setOldPassword("oldPass");
        request.setNewPassword("newPass");

        doThrow(new SecurityException("Invalid credentials")).when(gymFacade)
                .changeTraineePassword("John.Doe", "newPass"); // Fixed to 2 params

        mockMvc.perform(put("/api/users/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Unauthorized"));
    }

    @Test
    void testChangePassword_IllegalArgumentException_ReturnsBadRequest() throws Exception {
        mockSecurityContext();

        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setUsername("John.Doe");
        request.setOldPassword("oldPass");
        request.setNewPassword("newPass");

        doThrow(new IllegalArgumentException("Validation error")).when(gymFacade)
                .changeTraineePassword("John.Doe", "newPass"); // Fixed to 2 params

        mockMvc.perform(put("/api/users/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Bad Request"));
    }
}