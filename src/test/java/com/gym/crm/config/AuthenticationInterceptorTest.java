package com.gym.crm.config;

import com.gym.crm.facade.GymFacade;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationInterceptorTest {

    @Mock private GymFacade gymFacade;
    @Mock private HttpServletRequest request;
    @Mock private HttpServletResponse response;
    @Mock private Object handler;

    @InjectMocks
    private AuthenticationInterceptor interceptor;

    @Test
    void testPreHandle_RegistrationUrl_BypassesAuth() throws Exception {
        when(request.getMethod()).thenReturn("POST");
        when(request.getRequestURI()).thenReturn("/api/trainees");

        boolean result = interceptor.preHandle(request, response, handler);

        assertTrue(result);
        verify(gymFacade, never()).authenticateUser(anyString(), anyString());
    }

    @Test
    void testPreHandle_AuthHeaderMissing_ReturnsUnauthorized() throws Exception {
        when(request.getMethod()).thenReturn("GET");
        when(request.getRequestURI()).thenReturn("/api/trainees/John.Doe");
        when(request.getHeader("Authorization")).thenReturn(null);

        boolean result = interceptor.preHandle(request, response, handler);

        assertFalse(result);
        verify(response, times(1)).sendError(eq(HttpServletResponse.SC_UNAUTHORIZED), anyString());
    }

    @Test
    void testPreHandle_AuthHeaderSuccess() throws Exception {
        when(request.getMethod()).thenReturn("GET");
        when(request.getRequestURI()).thenReturn("/api/trainees/John.Doe");

        String credentials = "John.Doe:pass123";
        String base64 = Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
        when(request.getHeader("Authorization")).thenReturn("Basic " + base64);
        when(gymFacade.authenticateUser("John.Doe", "pass123")).thenReturn(true);

        boolean result = interceptor.preHandle(request, response, handler);

        assertTrue(result);
        verify(request, times(1)).setAttribute("authenticatedUser", "John.Doe");
    }
}