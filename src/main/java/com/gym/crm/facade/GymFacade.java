package com.gym.crm.facade;

import com.gym.crm.model.Trainee;
import com.gym.crm.model.Trainer;
import com.gym.crm.model.Training;
import com.gym.crm.service.TraineeService;
import com.gym.crm.service.TrainerService;
import com.gym.crm.service.TrainingService;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

@Component
public class GymFacade {
    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final TrainingService trainingService;

    public GymFacade(TraineeService traineeService, TrainerService trainerService, TrainingService trainingService) {
        this.traineeService = traineeService;
        this.trainerService = trainerService;
        this.trainingService = trainingService;
    }

    private boolean authenticate(String username, String password) {
        return traineeService.authenticate(username, password) || trainerService.authenticate(username, password);
    }

    private void checkAuth(String username, String password) {
        if (!authenticate(username, password)) {
            throw new SecurityException("Authentication failed: Invalid credentials!");
        }
    }

    // 1. Create Trainer Profile (No Auth Required)
    public Trainer createTrainer(Trainer trainer) {
        return trainerService.createTrainer(trainer);
    }

    // 2. Create Trainee Profile (No Auth Required)
    public Trainee createTrainee(Trainee trainee) {
        return traineeService.createTrainee(trainee);
    }

    // 3 & 4. Username and password matching (Authentication checks)
    public boolean authenticateUser(String username, String password) {
        return authenticate(username, password);
    }

    // 5. Select Trainer Profile by Username
    public Trainer selectTrainerByUsername(String authUser, String authPass, String targetUsername) {
        checkAuth(authUser, authPass);
        return trainerService.selectTrainerByUsername(targetUsername);
    }

    // 6. Select Trainee Profile by Username
    public Trainee selectTraineeByUsername(String authUser, String authPass, String targetUsername) {
        checkAuth(authUser, authPass);
        return traineeService.selectTraineeByUsername(targetUsername);
    }

    // 7. Trainee password change
    public void changeTraineePassword(String username, String oldPassword, String newPassword) {
        checkAuth(username, oldPassword);
        traineeService.changePassword(username, newPassword);
    }

    // 8. Trainer password change
    public void changeTrainerPassword(String username, String oldPassword, String newPassword) {
        checkAuth(username, oldPassword);
        trainerService.changePassword(username, newPassword);
    }

    // 9. Update trainer profile
    public Trainer updateTrainer(String username, String password, Trainer trainer) {
        checkAuth(username, password);
        return trainerService.updateTrainer(trainer);
    }

    // 10. Update trainee profile
    public Trainee updateTrainee(String username, String password, Trainee trainee) {
        checkAuth(username, password);
        return traineeService.updateTrainee(trainee);
    }

    // 11. Activate/De-activate trainee
    public void toggleTraineeActivation(String authUser, String authPass, String targetUsername, boolean isActive) {
        checkAuth(authUser, authPass);
        traineeService.toggleActivation(targetUsername, isActive);
    }

    // 12. Activate/De-activate trainer
    public void toggleTrainerActivation(String authUser, String authPass, String targetUsername, boolean isActive) {
        checkAuth(authUser, authPass);
        trainerService.toggleActivation(targetUsername, isActive);
    }

    // 13. Delete trainee profile by username (Cascade deletion - Requirement 7)
    public void deleteTrainee(String username, String password, String targetUsername) {
        checkAuth(username, password);
        traineeService.deleteTraineeByUsername(targetUsername);
    }

    // 14. Get Trainee Trainings List by criteria
    public List<Training> getTraineeTrainings(String username, String password, String targetUsername, Date fromDate, Date toDate, String trainerName, String trainingType) {
        checkAuth(username, password);
        return trainingService.getTraineeTrainings(targetUsername, fromDate, toDate, trainerName, trainingType);
    }

    // 15. Get Trainer Trainings List by criteria
    public List<Training> getTrainerTrainings(String username, String password, String targetUsername, Date fromDate, Date toDate, String traineeName) {
        checkAuth(username, password);
        return trainingService.getTrainerTrainings(targetUsername, fromDate, toDate, traineeName);
    }

    // 16. Add training
    public Training createTraining(String username, String password, Training training) {
        checkAuth(username, password);
        return trainingService.createTraining(training);
    }

    // 17. Get trainers list not assigned on trainee
    public List<Trainer> getUnassignedActiveTrainers(String username, String password, String traineeUsername) {
        checkAuth(username, password);
        return traineeService.getUnassignedActiveTrainers(traineeUsername);
    }

    // 18. Update Trainee's trainers list
    public void updateTraineeTrainersList(String username, String password, String traineeUsername, List<String> trainerUsernames) {
        checkAuth(username, password);
        traineeService.updateTraineeTrainersList(traineeUsername, trainerUsernames);
    }
}