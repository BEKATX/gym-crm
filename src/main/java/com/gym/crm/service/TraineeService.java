package com.gym.crm.service;

import com.gym.crm.dao.TraineeDAO;
import com.gym.crm.dao.TrainerDAO;
import com.gym.crm.model.Trainee;
import com.gym.crm.model.Trainer;
import com.gym.crm.model.Training;
import com.gym.crm.util.ProfileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.core.JmsTemplate; // Standard Spring JMS
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class TraineeService {
    private static final Logger log = LoggerFactory.getLogger(TraineeService.class);

    private TraineeDAO traineeDAO;
    private TrainerDAO trainerDAO;
    private ProfileUtils profileUtils;
    private PasswordEncoder passwordEncoder;
    private JmsTemplate jmsTemplate;

    @Value("${jms.queue.workload}")
    private String workloadQueue;

    @Autowired public void setTraineeDAO(TraineeDAO traineeDAO) { this.traineeDAO = traineeDAO; }
    @Autowired public void setTrainerDAO(TrainerDAO trainerDAO) { this.trainerDAO = trainerDAO; }
    @Autowired public void setProfileUtils(ProfileUtils profileUtils) { this.profileUtils = profileUtils; }
    @Autowired public void setPasswordEncoder(PasswordEncoder passwordEncoder) { this.passwordEncoder = passwordEncoder; }
    @Autowired public void setJmsTemplate(JmsTemplate jmsTemplate) { this.jmsTemplate = jmsTemplate; }

    public Trainee createTrainee(Trainee trainee) {
        log.info("Creating Trainee profile for: {} {}", trainee.getUser().getFirstName(), trainee.getUser().getLastName());

        List<String> allUsernames = new ArrayList<>();
        traineeDAO.findAll().forEach(t -> allUsernames.add(t.getUser().getUsername()));
        trainerDAO.findAll().forEach(t -> allUsernames.add(t.getUser().getUsername()));

        trainee.getUser().setUsername(profileUtils.generateUsername(
                trainee.getUser().getFirstName(),
                trainee.getUser().getLastName(),
                allUsernames
        ));

        String rawPassword = profileUtils.generatePassword();
        trainee.getUser().setRawPassword(rawPassword);
        trainee.getUser().setPassword(passwordEncoder.encode(rawPassword));
        trainee.getUser().setActive(true);

        return traineeDAO.save(trainee);
    }

    public Trainee updateTrainee(Trainee trainee) {
        log.info("Updating Trainee profile: {}", trainee.getUser().getUsername());
        return traineeDAO.save(trainee);
    }

    public void deleteTraineeByUsername(String username) {
        log.info("Deleting Trainee profile by username: {}", username);
        Trainee trainee = traineeDAO.findByUsername(username);
        if (trainee != null) {
            // Trigger Trainer Workload Downstream DELETE updates via JMS (Requirement 5 specifics)
            for (Training t : trainee.getTrainings()) {
                try {
                    Map<String, Object> payload = new HashMap<>();
                    payload.put("username", t.getTrainer().getUser().getUsername());
                    payload.put("firstName", t.getTrainer().getUser().getFirstName());
                    payload.put("lastName", t.getTrainer().getUser().getLastName());
                    payload.put("isActive", t.getTrainer().getUser().isActive());
                    payload.put("trainingDate", t.getTrainingDate());
                    payload.put("trainingDuration", t.getTrainingDuration());
                    payload.put("actionType", "DELETE");

                    jmsTemplate.convertAndSend(workloadQueue, payload, message -> {
                        String txId = MDC.get("transactionId");
                        if (txId != null) {
                            message.setStringProperty("transactionId", txId);
                        }
                        return message;
                    });
                } catch (Exception e) {
                    log.error("Failed to publish deletion workload message during trainee delete", e);
                }
            }
            traineeDAO.delete(trainee);
        }
    }

    @Transactional(readOnly = true)
    public Trainee selectTraineeByUsername(String username) {
        return traineeDAO.findByUsername(username);
    }

    @Transactional(readOnly = true)
    public boolean authenticate(String username, String password) {
        Trainee trainee = traineeDAO.findByUsername(username);
        return trainee != null && passwordEncoder.matches(password, trainee.getUser().getPassword());
    }

    public void changePassword(String username, String newPassword) {
        Trainee trainee = traineeDAO.findByUsername(username);
        if (trainee != null) {
            trainee.getUser().setPassword(passwordEncoder.encode(newPassword));
            traineeDAO.save(trainee);
        }
    }

    public void toggleActivation(String username, boolean isActive) {
        Trainee trainee = traineeDAO.findByUsername(username);
        if (trainee != null) {
            trainee.getUser().setActive(isActive);
            traineeDAO.save(trainee);
        }
    }

    @Transactional(readOnly = true)
    public List<Trainer> getUnassignedActiveTrainers(String traineeUsername) {
        return traineeDAO.findUnassignedActiveTrainers(traineeUsername);
    }

    public void updateTraineeTrainersList(String traineeUsername, List<String> trainerUsernames) {
        Trainee trainee = traineeDAO.findByUsername(traineeUsername);
        if (trainee != null) {
            List<Trainer> newTrainers = new ArrayList<>();
            for (String uname : trainerUsernames) {
                Trainer trainer = trainerDAO.findByUsername(uname);
                if (trainer != null) {
                    newTrainers.add(trainer);
                }
            }
            trainee.setTrainers(newTrainers);
            traineeDAO.save(trainee);
        }
    }
}