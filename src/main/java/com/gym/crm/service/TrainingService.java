package com.gym.crm.service;

import com.gym.crm.dao.TraineeDAO;
import com.gym.crm.dao.TrainerDAO;
import com.gym.crm.dao.TrainingDAO;
import com.gym.crm.model.Trainee;
import com.gym.crm.model.Trainer;
import com.gym.crm.model.Training;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.core.JmsTemplate; // Standard Spring JMS
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class TrainingService {
    private static final Logger log = LoggerFactory.getLogger(TrainingService.class);

    private TrainingDAO trainingDAO;
    private TraineeDAO traineeDAO;
    private TrainerDAO trainerDAO;
    private JmsTemplate jmsTemplate;

    @Value("${jms.queue.workload}")
    private String workloadQueue;

    @Autowired public void setTrainingDAO(TrainingDAO trainingDAO) { this.trainingDAO = trainingDAO; }
    @Autowired public void setTraineeDAO(TraineeDAO traineeDAO) { this.traineeDAO = traineeDAO; }
    @Autowired public void setTrainerDAO(TrainerDAO trainerDAO) { this.trainerDAO = trainerDAO; }
    @Autowired public void setJmsTemplate(JmsTemplate jmsTemplate) { this.jmsTemplate = jmsTemplate; }

    public Training createTraining(Training training) {
        log.info("Creating Training: {}", training.getTrainingName());

        Trainee trainee = traineeDAO.findByUsername(training.getTrainee().getUser().getUsername());
        Trainer trainer = trainerDAO.findByUsername(training.getTrainer().getUser().getUsername());

        if (trainee == null || trainer == null) {
            throw new IllegalArgumentException("Invalid training associations");
        }

        training.setTrainee(trainee);
        training.setTrainer(trainer);
        training.setTrainingType(trainer.getSpecialization());

        Training saved = trainingDAO.save(training);

        // Fulfills Requirement 1: Asynchronous ActiveMQ message publishing
        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("username", trainer.getUser().getUsername());
            payload.put("firstName", trainer.getUser().getFirstName());
            payload.put("lastName", trainer.getUser().getLastName());
            payload.put("isActive", trainer.getUser().isActive());
            payload.put("trainingDate", training.getTrainingDate());
            payload.put("trainingDuration", training.getTrainingDuration());
            payload.put("actionType", "ADD");

            // Publishes the workload and propagates the transactionId as a JMS property (Requirement 8)
            jmsTemplate.convertAndSend(workloadQueue, payload, message -> {
                String txId = MDC.get("transactionId");
                if (txId != null) {
                    message.setStringProperty("transactionId", txId);
                }
                return message;
            });
            log.info("Successfully published ADD workload message for: {}", trainer.getUser().getUsername());
        } catch (Exception e) {
            log.error("Failed to publish workload message to ActiveMQ", e);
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