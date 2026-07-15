package com.gym.crm.controller;

import com.gym.crm.dao.TrainingTypeDAO;
import com.gym.crm.dto.*;
import com.gym.crm.facade.GymFacade;
import com.gym.crm.model.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@Tag(name = "Training API", description = "Endpoints for managing training sessions and training types")
public class TrainingController {

    @Autowired
    private GymFacade gymFacade;

    @Autowired
    private TrainingTypeDAO trainingTypeDAO;

    @PostMapping("/trainings")
    @Operation(summary = "Add a new training session")
    public ResponseEntity<Void> addTraining(
            @RequestAttribute("authenticatedUser") String authUser,
            @RequestAttribute("authenticatedPass") String authPass,
            @Valid @RequestBody TrainingRequest request) {

        Training training = new Training();
        training.setTrainingName(request.getTrainingName());
        training.setTrainingDate(request.getTrainingDate());
        training.setTrainingDuration(request.getTrainingDuration());

        Trainee trainee = new Trainee();
        User traineeUser = new User();
        traineeUser.setUsername(request.getTraineeUsername());
        trainee.setUser(traineeUser);
        training.setTrainee(trainee);

        Trainer trainer = new Trainer();
        User trainerUser = new User();
        trainerUser.setUsername(request.getTrainerUsername());
        trainer.setUser(trainerUser);
        training.setTrainer(trainer);

        // Standard stub for trainingType; service layer handles mapping
        TrainingType dummyType = new TrainingType();
        training.setTrainingType(dummyType);

        gymFacade.createTraining(authUser, authPass, training);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/training-types")
    @Operation(summary = "Get all available training types")
    public ResponseEntity<List<TrainingTypeResponse>> getTrainingTypes(
            @RequestAttribute("authenticatedUser") String authUser,
            @RequestAttribute("authenticatedPass") String authPass) {

        List<TrainingTypeResponse> list = trainingTypeDAO.findAll().stream()
                .map(t -> new TrainingTypeResponse(t.getTrainingTypeName(), t.getId()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(list);
    }
}