package com.gym.crm.controller;

import com.gym.crm.dto.*;
import com.gym.crm.facade.GymFacade;
import com.gym.crm.model.Trainee;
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
@RequestMapping("/api/trainees")
@Tag(name = "Trainee API", description = "Endpoints for managing trainee profiles")
public class TraineeController {

    @Autowired private GymFacade gymFacade;
    @Autowired private MonitoringService monitoringService; // Injecting custom Prometheus metrics

    @PostMapping
    @Operation(summary = "Register a new Trainee")
    public ResponseEntity<RegistrationResponse> register(@Valid @RequestBody TraineeRegistrationRequest request) {
        monitoringService.incrementRegistrations();

        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());

        Trainee trainee = new Trainee();
        trainee.setUser(user);
        trainee.setDateOfBirth(request.getDateOfBirth());
        trainee.setAddress(request.getAddress());

        Trainee saved = gymFacade.createTrainee(trainee);
        // Correctly retrieves the transient unhashed password for the response
        return ResponseEntity.ok(new RegistrationResponse(saved.getUser().getUsername(), saved.getUser().getRawPassword()));
    }

    @GetMapping("/{username}")
    @Operation(summary = "Get Trainee profile details")
    public ResponseEntity<TraineeProfileResponse> getProfile(
            @RequestAttribute("authenticatedUser") String authUser,
            @RequestAttribute("authenticatedPass") String authPass,
            @PathVariable("username") String username) {

        Trainee trainee = gymFacade.selectTraineeByUsername(authUser, authPass, username);
        if (trainee == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(mapToProfileResponse(trainee));
    }

    @PutMapping("/{username}")
    @Operation(summary = "Update Trainee profile")
    public ResponseEntity<TraineeProfileResponse> updateProfile(
            @RequestAttribute("authenticatedUser") String authUser,
            @RequestAttribute("authenticatedPass") String authPass,
            @PathVariable("username") String username,
            @Valid @RequestBody TraineeUpdateRequest request) {

        Trainee trainee = gymFacade.selectTraineeByUsername(authUser, authPass, username);
        if (trainee == null) return ResponseEntity.notFound().build();

        trainee.getUser().setFirstName(request.getFirstName());
        trainee.getUser().setLastName(request.getLastName());
        trainee.setDateOfBirth(request.getDateOfBirth());
        trainee.setAddress(request.getAddress());
        trainee.getUser().setActive(request.getIsActive());

        Trainee updated = gymFacade.updateTrainee(authUser, authPass, trainee);
        return ResponseEntity.ok(mapToProfileResponse(updated));
    }

    @DeleteMapping("/{username}")
    @Operation(summary = "Delete Trainee profile")
    public ResponseEntity<Void> deleteProfile(
            @RequestAttribute("authenticatedUser") String authUser,
            @RequestAttribute("authenticatedPass") String authPass,
            @PathVariable("username") String username) {
        gymFacade.deleteTrainee(authUser, authPass, username);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/{username}/status")
    @Operation(summary = "Activate/De-activate Trainee profile")
    public ResponseEntity<Void> toggleStatus(
            @RequestAttribute("authenticatedUser") String authUser,
            @RequestAttribute("authenticatedPass") String authPass,
            @PathVariable("username") String username,
            @Valid @RequestBody StatusRequest request) {
        gymFacade.toggleTraineeActivation(authUser, authPass, username, request.getIsActive());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{username}/unassigned-trainers")
    @Operation(summary = "Get unassigned active trainers")
    public ResponseEntity<List<TrainerResponse>> getUnassignedTrainers(
            @RequestAttribute("authenticatedUser") String authUser,
            @RequestAttribute("authenticatedPass") String authPass,
            @PathVariable("username") String username) {
        List<TrainerResponse> list = gymFacade.getUnassignedActiveTrainers(authUser, authPass, username)
                .stream().map(tr -> new TrainerResponse(
                        tr.getUser().getUsername(),
                        tr.getUser().getFirstName(),
                        tr.getUser().getLastName(),
                        tr.getSpecialization().getTrainingTypeName()
                )).collect(Collectors.toList());
        return ResponseEntity.ok(list);
    }

    @PutMapping("/{username}/trainers")
    @Operation(summary = "Update Trainee's trainers list")
    public ResponseEntity<List<TrainerResponse>> updateTrainersList(
            @RequestAttribute("authenticatedUser") String authUser,
            @RequestAttribute("authenticatedPass") String authPass,
            @PathVariable("username") String username,
            @Valid @RequestBody UpdateTrainersListRequest request) {

        gymFacade.updateTraineeTrainersList(authUser, authPass, username, request.getTrainerUsernames());
        Trainee updated = gymFacade.selectTraineeByUsername(authUser, authPass, username);
        List<TrainerResponse> list = updated.getTrainers().stream().map(tr -> new TrainerResponse(
                tr.getUser().getUsername(),
                tr.getUser().getFirstName(),
                tr.getUser().getLastName(),
                tr.getSpecialization().getTrainingTypeName()
        )).collect(Collectors.toList());
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{username}/trainings")
    @Operation(summary = "Get Trainee trainings list")
    public ResponseEntity<List<TrainingResponse>> getTrainings(
            @RequestAttribute("authenticatedUser") String authUser,
            @RequestAttribute("authenticatedPass") String authPass,
            @PathVariable("username") String username,
            @RequestParam(value = "periodFrom", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date fromDate,
            @RequestParam(value = "periodTo", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date toDate,
            @RequestParam(value = "trainerName", required = false) String trainerName,
            @RequestParam(value = "trainingType", required = false) String trainingType) {

        List<TrainingResponse> list = gymFacade.getTraineeTrainings(authUser, authPass, username, fromDate, toDate, trainerName, trainingType)
                .stream().map(t -> new TrainingResponse(
                        t.getTrainingName(),
                        t.getTrainingDate(),
                        t.getTrainingType().getTrainingTypeName(),
                        t.getTrainingDuration(),
                        t.getTrainer().getUser().getFirstName() + " " + t.getTrainer().getUser().getLastName()
                )).collect(Collectors.toList());
        return ResponseEntity.ok(list);
    }

    private TraineeProfileResponse mapToProfileResponse(Trainee trainee) {
        TraineeProfileResponse resp = new TraineeProfileResponse();
        resp.setFirstName(trainee.getUser().getFirstName());
        resp.setLastName(trainee.getUser().getLastName());
        resp.setDateOfBirth(trainee.getDateOfBirth());
        resp.setAddress(trainee.getAddress());
        resp.setActive(trainee.getUser().isActive());
        resp.setTrainers(trainee.getTrainers().stream().map(tr -> new TrainerResponse(
                tr.getUser().getUsername(),
                tr.getUser().getFirstName(),
                tr.getUser().getLastName(),
                tr.getSpecialization().getTrainingTypeName()
        )).collect(Collectors.toList()));
        return resp;
    }
}