package com.gym.crm.controller;

import com.gym.crm.dto.ChangePasswordRequest;
import com.gym.crm.dto.LoginRequest;
import com.gym.crm.dto.RegistrationResponse;
import com.gym.crm.facade.GymFacade;
import com.gym.crm.security.JwtTokenUtil;
import com.gym.crm.security.LoginAttemptService;
import com.gym.crm.monitoring.MonitoringService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@Tag(name = "User API", description = "Endpoints for user login and password modifications")
public class UserController {

    @Autowired private GymFacade gymFacade;
    @Autowired private AuthenticationManager authenticationManager;
    @Autowired private JwtTokenUtil jwtTokenUtil;
    @Autowired private LoginAttemptService loginAttemptService;
    @Autowired private MonitoringService monitoringService;

    // Converted to POST with JSON body (Protects credentials and logs - Note 2)
    @PostMapping("/login")
    @Operation(summary = "Login and receive a JWT Bearer Token")
    public ResponseEntity<RegistrationResponse> login(@Valid @RequestBody LoginRequest request) {
        monitoringService.incrementLoginAttempts();

        if (loginAttemptService.isBlocked(request.getUsername())) {
            throw new SecurityException("User is temporarily blocked for 5 minutes due to 3 failed attempts.");
        }

        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        } catch (Exception e) {
            throw new SecurityException("Authentication failed: Invalid credentials!");
        }

        String token = jwtTokenUtil.generateToken(request.getUsername());
        return ResponseEntity.ok()
                .header("Authorization", "Bearer " + token)
                .body(new RegistrationResponse(request.getUsername(), token));
    }

    @PutMapping("/password")
    @Operation(summary = "Change user password")
    public ResponseEntity<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        String authUser = SecurityContextHolder.getContext().getAuthentication().getName(); // Extracted securely
        gymFacade.changeTraineePassword(authUser, request.getNewPassword());
        return ResponseEntity.ok().build();
    }
}