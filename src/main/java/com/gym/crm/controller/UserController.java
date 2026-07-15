package com.gym.crm.controller;

import com.gym.crm.dto.ChangePasswordRequest;
import com.gym.crm.facade.GymFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@Tag(name = "User API", description = "Endpoints for user login and password modifications")
public class UserController {

    @Autowired
    private GymFacade gymFacade;

    @GetMapping("/login")
    @Operation(summary = "Login authentication check")
    public ResponseEntity<Void> login(
            @RequestAttribute("authenticatedUser") String authUser,
            @RequestAttribute("authenticatedPass") String authPass) {
        return ResponseEntity.ok().build();
    }

    @PutMapping("/password")
    @Operation(summary = "Change user password")
    public ResponseEntity<Void> changePassword(
            @RequestAttribute("authenticatedUser") String authUser,
            @RequestAttribute("authenticatedPass") String authPass,
            @Valid @RequestBody ChangePasswordRequest request) {
        gymFacade.changeTraineePassword(authUser, authPass, request.getNewPassword());
        return ResponseEntity.ok().build();
    }
}