package com.gym.crm.controller;

import com.gym.crm.dto.ChangePasswordRequest;
import com.gym.crm.dto.RegistrationResponse;
import com.gym.crm.facade.GymFacade;
import com.gym.crm.security.JwtTokenUtil;
import com.gym.crm.security.LoginAttemptService;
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

    // Requirement 3 & 6: Login functionality returning a JWT Bearer Token
    @GetMapping("/login")
    @Operation(summary = "Login and receive a JWT Bearer Token")
    public ResponseEntity<RegistrationResponse> login(
            @RequestParam("username") String username,
            @RequestParam("password") String password) {

        // Brute-force protection: check if blocked before attempting auth
        if (loginAttemptService.isBlocked(username)) {
            throw new SecurityException("User is temporarily blocked for 5 minutes due to 3 failed attempts.");
        }

        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, password));
        } catch (Exception e) {
            throw new SecurityException("Authentication failed: Invalid credentials!");
        }

        String token = jwtTokenUtil.generateToken(username);
        return ResponseEntity.ok()
                .header("Authorization", "Bearer " + token)
                .body(new RegistrationResponse(username, token));
    }

    @PutMapping("/password")
    @Operation(summary = "Change user password")
    public ResponseEntity<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        // Automatically extracts the currently authenticated user from SecurityContext!
        String authUser = SecurityContextHolder.getContext().getAuthentication().getName();
        gymFacade.changeTraineePassword(authUser, request.getOldPassword(), request.getNewPassword());
        return ResponseEntity.ok().build();
    }
}