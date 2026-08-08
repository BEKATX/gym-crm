package com.gym.crm.service;

import com.gym.crm.dao.TraineeDAO;
import com.gym.crm.dao.TrainerDAO;
import com.gym.crm.dao.TrainingTypeDAO; // Added
import com.gym.crm.model.Trainer;
import com.gym.crm.model.TrainingType; // Added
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
    private TrainingTypeDAO trainingTypeDAO; // Added
    private ProfileUtils profileUtils;
    private PasswordEncoder passwordEncoder;

    @Autowired public void setTrainerDAO(TrainerDAO trainerDAO) { this.trainerDAO = trainerDAO; }
    @Autowired public void setTraineeDAO(TraineeDAO traineeDAO) { this.traineeDAO = traineeDAO; }
    @Autowired public void setTrainingTypeDAO(TrainingTypeDAO trainingTypeDAO) { this.trainingTypeDAO = trainingTypeDAO; } // Added
    @Autowired public void setProfileUtils(ProfileUtils profileUtils) { this.profileUtils = profileUtils; }
    @Autowired public void setPasswordEncoder(PasswordEncoder passwordEncoder) { this.passwordEncoder = passwordEncoder; }

    public Trainer createTrainer(Trainer trainer) {
        log.info("Creating Trainer profile for: {} {}", trainer.getUser().getFirstName(), trainer.getUser().getLastName());

        // FIXED: Resolve the transient specialization from the database first (Resolves TransientPropertyValueException) (Requirement 12)
        TrainingType spec = trainingTypeDAO.findByName(trainer.getSpecialization().getTrainingTypeName());
        if (spec == null) {
            throw new IllegalArgumentException("Invalid training specialization: " + trainer.getSpecialization().getTrainingTypeName());
        }
        trainer.setSpecialization(spec);

        List<String> allUsernames = new ArrayList<>();
        trainerDAO.findAll().forEach(t -> allUsernames.add(t.getUser().getUsername()));
        traineeDAO.findAll().forEach(t -> allUsernames.add(t.getUser().getUsername()));

        trainer.getUser().setUsername(profileUtils.generateUsername(
                trainer.getUser().getFirstName(),
                trainer.getUser().getLastName(),
                allUsernames
        ));

        String rawPassword = profileUtils.generatePassword();
        trainer.getUser().setRawPassword(rawPassword);
        trainer.getUser().setPassword(passwordEncoder.encode(rawPassword));
        trainer.getUser().setActive(true);

        return trainerDAO.save(trainer);
    }

    public Trainer updateTrainer(Trainer trainer) {
        log.info("Updating Trainer profile: {}", trainer.getUser().getUsername());

        // Ensure specialization is attached on update
        TrainingType spec = trainingTypeDAO.findByName(trainer.getSpecialization().getTrainingTypeName());
        if (spec != null) {
            trainer.setSpecialization(spec);
        }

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