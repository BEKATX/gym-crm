package com.gym.crm.service;

import com.gym.crm.dao.TraineeDAO;
import com.gym.crm.dao.TrainerDAO;
import com.gym.crm.model.Trainee;
import com.gym.crm.model.Trainer;
import com.gym.crm.util.ProfileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional // Requirement 15: Use transaction management
public class TraineeService {
    private static final Logger log = LoggerFactory.getLogger(TraineeService.class);

    private TraineeDAO traineeDAO;
    private TrainerDAO trainerDAO;
    private ProfileUtils profileUtils;

    @Autowired public void setTraineeDAO(TraineeDAO traineeDAO) { this.traineeDAO = traineeDAO; }
    @Autowired public void setTrainerDAO(TrainerDAO trainerDAO) { this.trainerDAO = trainerDAO; }
    @Autowired public void setProfileUtils(ProfileUtils profileUtils) { this.profileUtils = profileUtils; }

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
        trainee.getUser().setPassword(profileUtils.generatePassword());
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
            traineeDAO.delete(trainee); // Triggers JPA cascade delete of trainings (Requirement 7)
        }
    }

    @Transactional(readOnly = true)
    public Trainee selectTraineeByUsername(String username) {
        return traineeDAO.findByUsername(username);
    }

    @Transactional(readOnly = true)
    public boolean authenticate(String username, String password) {
        Trainee trainee = traineeDAO.findByUsername(username);
        return trainee != null && trainee.getUser().getPassword().equals(password);
    }

    public void changePassword(String username, String newPassword) {
        Trainee trainee = traineeDAO.findByUsername(username);
        if (trainee != null) {
            trainee.getUser().setPassword(newPassword);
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