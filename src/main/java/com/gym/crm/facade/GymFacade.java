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

    public Trainer createTrainer(Trainer trainer) {
        return trainerService.createTrainer(trainer);
    }

    public Trainee createTrainee(Trainee trainee) {
        return traineeService.createTrainee(trainee);
    }

    public boolean authenticateUser(String username, String password) {
        return traineeService.authenticate(username, password) || trainerService.authenticate(username, password);
    }

    public Trainer selectTrainerByUsername(String targetUsername) {
        return trainerService.selectTrainerByUsername(targetUsername);
    }

    public Trainee selectTraineeByUsername(String targetUsername) {
        return traineeService.selectTraineeByUsername(targetUsername);
    }

    public void changeTraineePassword(String username, String newPassword) {
        traineeService.changePassword(username, newPassword);
    }

    public void changeTrainerPassword(String username, String newPassword) {
        trainerService.changePassword(username, newPassword);
    }

    public Trainer updateTrainer(Trainer trainer) {
        return trainerService.updateTrainer(trainer);
    }

    public Trainee updateTrainee(Trainee trainee) {
        return traineeService.updateTrainee(trainee);
    }

    public void toggleTraineeActivation(String targetUsername, boolean isActive) {
        traineeService.toggleActivation(targetUsername, isActive);
    }

    public void toggleTrainerActivation(String targetUsername, boolean isActive) {
        trainerService.toggleActivation(targetUsername, isActive);
    }

    public void deleteTrainee(String targetUsername) {
        traineeService.deleteTraineeByUsername(targetUsername);
    }

    public List<Training> getTraineeTrainings(String targetUsername, Date fromDate, Date toDate, String trainerName, String trainingType) {
        return trainingService.getTraineeTrainings(targetUsername, fromDate, toDate, trainerName, trainingType);
    }

    public List<Training> getTrainerTrainings(String targetUsername, Date fromDate, Date toDate, String traineeName) {
        return trainingService.getTrainerTrainings(targetUsername, fromDate, toDate, traineeName);
    }

    public Training createTraining(Training training) {
        return trainingService.createTraining(training);
    }

    public List<Trainer> getUnassignedActiveTrainers(String traineeUsername) {
        return traineeService.getUnassignedActiveTrainers(traineeUsername);
    }

    public void updateTraineeTrainersList(String traineeUsername, List<String> trainerUsernames) {
        traineeService.updateTraineeTrainersList(traineeUsername, trainerUsernames);
    }
}