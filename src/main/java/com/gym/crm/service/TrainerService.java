package com.gym.crm.service;

import com.gym.crm.dao.TraineeDAO;
import com.gym.crm.dao.TrainerDAO;
import com.gym.crm.model.Trainer;
import com.gym.crm.util.ProfileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class TrainerService {
    private static final Logger log = LoggerFactory.getLogger(TrainerService.class);

    private TrainerDAO trainerDAO;
    private TraineeDAO traineeDAO;
    private ProfileUtils profileUtils;
    private PasswordEncoder passwordEncoder;

    @Autowired public void setTrainerDAO(TrainerDAO trainerDAO) { this.trainerDAO = trainerDAO; }
    @Autowired public void setTraineeDAO(TraineeDAO traineeDAO) { this.traineeDAO = traineeDAO; }
    @Autowired public void setProfileUtils(ProfileUtils profileUtils) { this.profileUtils = profileUtils; }
    @Autowired public void setPasswordEncoder(PasswordEncoder passwordEncoder) { this.passwordEncoder = passwordEncoder; }

    public Trainer createTrainer(Trainer trainer) {
        log.info("Creating Trainer profile for: {} {}", trainer.getUser().getFirstName(), trainer.getUser().getLastName());

        List<String> allUsernames = new ArrayList<>();
        trainerDAO.findAll().forEach(t -> allUsernames.add(t.getUser().getUsername()));
        traineeDAO.findAll().forEach(t -> allUsernames.add(t.getUser().getUsername()));

        trainer.getUser().setUsername(profileUtils.generateUsername(
                trainer.getUser().getFirstName(),
                trainer.getUser().getLastName(),
                allUsernames
        ));

        // Requirement 2: Salt and hashing
        String rawPassword = profileUtils.generatePassword();
        trainer.getUser().setRawPassword(rawPassword); // Kept transiently in memory for response
        trainer.getUser().setPassword(passwordEncoder.encode(rawPassword)); // Saved hashed to DB
        trainer.getUser().setActive(true);

        return trainerDAO.save(trainer);
    }

    public Trainer updateTrainer(Trainer trainer) {
        log.info("Updating Trainer profile: {}", trainer.getUser().getUsername());
        return trainerDAO.save(trainer);
    }

    @Transactional(readOnly = true)
    public Trainer selectTrainerByUsername(String username) {
        return trainerDAO.findByUsername(username);
    }

    @Transactional(readOnly = true)
    public boolean authenticate(String username, String password) {
        Trainer trainer = trainerDAO.findByUsername(username);
        return trainer != null && passwordEncoder.matches(password, trainer.getUser().getPassword());
    }

    public void changePassword(String username, String newPassword) {
        Trainer trainer = trainerDAO.findByUsername(username);
        if (trainer != null) {
            trainer.getUser().setPassword(passwordEncoder.encode(newPassword));
            trainerDAO.save(trainer);
        }
    }

    public void toggleActivation(String username, boolean isActive) {
        Trainer trainer = trainerDAO.findByUsername(username);
        if (trainer != null) {
            trainer.getUser().setActive(isActive);
            trainerDAO.save(trainer);
        }
    }
}