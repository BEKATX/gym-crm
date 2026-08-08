package com.gym.crm.service;

import com.gym.crm.dao.TraineeDAO;
import com.gym.crm.dao.TrainerDAO;
import com.gym.crm.dao.TrainingDAO;
import com.gym.crm.model.Trainee;
import com.gym.crm.model.Trainer;
import com.gym.crm.model.Training;
import com.gym.crm.client.WorkloadFeignClient;
import com.gym.crm.client.dto.TrainerWorkloadRequest;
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
    private WorkloadFeignClient workloadFeignClient;

    @Autowired public void setTrainingDAO(TrainingDAO trainingDAO) { this.trainingDAO = trainingDAO; }
    @Autowired public void setTraineeDAO(TraineeDAO traineeDAO) { this.traineeDAO = traineeDAO; }
    @Autowired public void setTrainerDAO(TrainerDAO trainerDAO) { this.trainerDAO = trainerDAO; }
    @Autowired public void setWorkloadFeignClient(WorkloadFeignClient workloadFeignClient) { this.workloadFeignClient = workloadFeignClient; }

    public Training createTraining(Training training) {
        log.info("Creating Training: {}", training.getTrainingName());

        Trainee trainee = traineeDAO.findByUsername(training.getTrainee().getUser().getUsername());
        Trainer trainer = trainerDAO.findByUsername(training.getTrainer().getUser().getUsername());

        // FIXED: The Training Type is automatically assigned from the Trainer's Specialization (Resolves 400 error)
        if (trainee == null || trainer == null) {
            throw new IllegalArgumentException("Invalid training associations");
        }

        training.setTrainee(trainee);
        training.setTrainer(trainer);
        training.setTrainingType(trainer.getSpecialization()); // Automatically links to the trainer's specialization

        Training saved = trainingDAO.save(training);

        // Call Secondary microservice when new training is added
        try {
            TrainerWorkloadRequest req = new TrainerWorkloadRequest(
                    trainer.getUser().getUsername(),
                    trainer.getUser().getFirstName(),
                    trainer.getUser().getLastName(),
                    trainer.getUser().isActive(),
                    training.getTrainingDate(),
                    training.getTrainingDuration(),
                    "ADD"
            );
            workloadFeignClient.updateWorkload(req);
        } catch (Exception e) {
            log.error("Failed to propagate training addition to workload service", e);
        }

        return saved;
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