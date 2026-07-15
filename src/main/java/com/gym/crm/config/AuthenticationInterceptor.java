package com.gym.crm.config;

import com.gym.crm.facade.GymFacade;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Component
public class AuthenticationInterceptor implements HandlerInterceptor {

    @Autowired
    private GymFacade gymFacade;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String method = request.getMethod();
        String path = request.getRequestURI();

        // Allow registration and swagger docs to bypass authentication checks
        if (("POST".equalsIgnoreCase(method) && (path.equals("/api/trainees") || path.equals("/api/trainers")))
                || path.contains("swagger") || path.contains("api-docs") || path.contains("v3")) {
            return true;
        }

        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Basic ")) {
            String base64Credentials = authHeader.substring("Basic ".length()).trim();
            byte[] decoded = Base64.getDecoder().decode(base64Credentials);
            String credentials = new String(decoded, StandardCharsets.UTF_8);
            String[] values = credentials.split(":", 2);
            if (values.length == 2) {
                String username = values[0];
                String password = values[1];
                if (gymFacade.authenticateUser(username, password)) {
                    request.setAttribute("authenticatedUser", username);
                    request.setAttribute("authenticatedPass", password);
                    return true;
                }
            }
        }

        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized: Invalid credentials");
        return false;
    }
}