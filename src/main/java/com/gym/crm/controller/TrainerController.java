package com.gym.crm.controller;

import com.gym.crm.dto.*;
import com.gym.crm.facade.GymFacade;
import com.gym.crm.model.Trainer;
import com.gym.crm.model.User;
import com.gym.crm.monitoring.MonitoringService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/trainers")
@Tag(name = "Trainer API", description = "Endpoints for managing trainer profiles")
public class TrainerController {

    @Autowired private GymFacade gymFacade;
    @Autowired private MonitoringService monitoringService; // Injecting custom Prometheus metrics

    // ... inside TrainerController.java ...
    @PostMapping
    @Operation(summary = "Register a new Trainer")
    public ResponseEntity<RegistrationResponse> register(@Valid @RequestBody TrainerRegistrationRequest request) {
        monitoringService.incrementRegistrations();

        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());

        Trainer trainer = new Trainer();
        trainer.setUser(user);
        com.gym.crm.model.TrainingType type = new com.gym.crm.model.TrainingType();
        type.setTrainingTypeName(request.getSpecialization());
        trainer.setSpecialization(type);

        Trainer saved = gymFacade.createTrainer(trainer);
        // Correctly retrieves the transient unhashed password for the response
        return ResponseEntity.ok(new RegistrationResponse(saved.getUser().getUsername(), saved.getUser().getRawPassword()));
    }

    @GetMapping("/{username}")
    @Operation(summary = "Get Trainer profile details")
    public ResponseEntity<TrainerProfileResponse> getProfile(
            @RequestAttribute("authenticatedUser") String authUser,
            @RequestAttribute("authenticatedPass") String authPass,
            @PathVariable("username") String username) {

        Trainer trainer = gymFacade.selectTrainerByUsername(authUser, authPass, username);
        if (trainer == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(mapToProfileResponse(trainer));
    }

    @PutMapping("/{username}")
    @Operation(summary = "Update Trainer profile")
    public ResponseEntity<TrainerProfileResponse> updateProfile(
            @RequestAttribute("authenticatedUser") String authUser,
            @RequestAttribute("authenticatedPass") String authPass,
            @PathVariable("username") String username,
            @Valid @RequestBody TrainerUpdateRequest request) {

        Trainer trainer = gymFacade.selectTrainerByUsername(authUser, authPass, username);
        if (trainer == null) return ResponseEntity.notFound().build();

        trainer.getUser().setFirstName(request.getFirstName());
        trainer.getUser().setLastName(request.getLastName());
        trainer.getUser().setActive(request.getIsActive());

        Trainer updated = gymFacade.updateTrainer(authUser, authPass, trainer);
        return ResponseEntity.ok(mapToProfileResponse(updated));
    }

    @PatchMapping("/{username}/status")
    @Operation(summary = "Activate/De-activate Trainer profile")
    public ResponseEntity<Void> toggleStatus(
            @RequestAttribute("authenticatedUser") String authUser,
            @RequestAttribute("authenticatedPass") String authPass,
            @PathVariable("username") String username,
            @Valid @RequestBody StatusRequest request) {
        gymFacade.toggleTrainerActivation(authUser, authPass, username, request.getIsActive());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{username}/trainings")
    @Operation(summary = "Get Trainer trainings list")
    public ResponseEntity<List<TrainingResponse>> getTrainings(
            @RequestAttribute("authenticatedUser") String authUser,
            @RequestAttribute("authenticatedPass") String authPass,
            @PathVariable("username") String username,
            @RequestParam(value = "periodFrom", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date fromDate,
            @RequestParam(value = "periodTo", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date toDate,
            @RequestParam(value = "traineeName", required = false) String traineeName) {

        List<TrainingResponse> list = gymFacade.getTrainerTrainings(authUser, authPass, username, fromDate, toDate, traineeName)
                .stream().map(t -> new TrainingResponse(
                        t.getTrainingName(),
                        t.getTrainingDate(),
                        t.getTrainingType().getTrainingTypeName(),
                        t.getTrainingDuration(),
                        t.getTrainee().getUser().getFirstName() + " " + t.getTrainee().getUser().getLastName()
                )).collect(Collectors.toList());
        return ResponseEntity.ok(list);
    }

    private TrainerProfileResponse mapToProfileResponse(Trainer trainer) {
        TrainerProfileResponse resp = new TrainerProfileResponse();
        resp.setFirstName(trainer.getUser().getFirstName());
        resp.setLastName(trainer.getUser().getLastName());
        resp.setSpecialization(trainer.getSpecialization().getTrainingTypeName());
        resp.setActive(trainer.getUser().isActive());
        resp.setTrainees(trainer.getTrainees().stream().map(t -> new TraineeResponse(
                t.getUser().getUsername(),
                t.getUser().getFirstName(),
                t.getUser().getLastName()
        )).collect(Collectors.toList()));
        return resp;
    }
}