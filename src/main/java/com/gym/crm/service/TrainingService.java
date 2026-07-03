package com.gym.crm.service;

import com.gym.crm.dao.TraineeDAO;
import com.gym.crm.dao.TrainerDAO;
import com.gym.crm.dao.TrainingDAO;
import com.gym.crm.dao.TrainingTypeDAO;
import com.gym.crm.model.Trainee;
import com.gym.crm.model.Trainer;
import com.gym.crm.model.Training;
import com.gym.crm.model.TrainingType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
@Transactional
public class TrainingService {
    private static final Logger log = LoggerFactory.getLogger(TrainingService.class);

    private TrainingDAO trainingDAO;
    private TraineeDAO traineeDAO;
    private TrainerDAO trainerDAO;
    private TrainingTypeDAO trainingTypeDAO;

    @Autowired public void setTrainingDAO(TrainingDAO trainingDAO) { this.trainingDAO = trainingDAO; }
    @Autowired public void setTraineeDAO(TraineeDAO traineeDAO) { this.traineeDAO = traineeDAO; }
    @Autowired public void setTrainerDAO(TrainerDAO trainerDAO) { this.trainerDAO = trainerDAO; }
    @Autowired public void setTrainingTypeDAO(TrainingTypeDAO trainingTypeDAO) { this.trainingTypeDAO = trainingTypeDAO; }

    public Training createTraining(Training training) {
        log.info("Creating Training: {}", training.getTrainingName());

        Trainee trainee = traineeDAO.findByUsername(training.getTrainee().getUser().getUsername());
        Trainer trainer = trainerDAO.findByUsername(training.getTrainer().getUser().getUsername());
        TrainingType type = trainingTypeDAO.findByName(training.getTrainingType().getTrainingTypeName());

        if (trainee == null || trainer == null || type == null) {
            throw new IllegalArgumentException("Invalid training associations");
        }

        training.setTrainee(trainee);
        training.setTrainer(trainer);
        training.setTrainingType(type);

        return trainingDAO.save(training);
    }

    @Transactional(readOnly = true)
    public List<Training> getTraineeTrainings(String username, Date fromDate, Date toDate, String trainerName, String trainingTypeName) {
        return trainingDAO.findTraineeTrainings(username, fromDate, toDate, trainerName, trainingTypeName);
    }

    @Transactional(readOnly = true)
    public List<Training> getTrainerTrainings(String username, Date fromDate, Date toDate, String traineeName) {
        return trainingDAO.findTrainerTrainings(username, fromDate, toDate, traineeName);
    }
}