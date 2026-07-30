package com.gym.crm.security;

import com.gym.crm.dao.TraineeDAO;
import com.gym.crm.dao.TrainerDAO;
import com.gym.crm.model.Trainee;
import com.gym.crm.model.Trainer;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
import java.util.ArrayList;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final TraineeDAO traineeDAO;
    private final TrainerDAO trainerDAO;
    private final LoginAttemptService loginAttemptService;

    public CustomUserDetailsService(TraineeDAO traineeDAO, TrainerDAO trainerDAO, LoginAttemptService loginAttemptService) {
        this.traineeDAO = traineeDAO;
        this.trainerDAO = trainerDAO;
        this.loginAttemptService = loginAttemptService;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        if (loginAttemptService.isBlocked(username)) {
            throw new LockedException("User is blocked for 5 minutes due to 3 unsuccessful login attempts.");
        }

        com.gym.crm.model.User userModel = null;
        Trainee trainee = traineeDAO.findByUsername(username);
        if (trainee != null) {
            userModel = trainee.getUser();
        } else {
            Trainer trainer = trainerDAO.findByUsername(username);
            if (trainer != null) {
                userModel = trainer.getUser();
            }
        }

        if (userModel == null) {
            throw new UsernameNotFoundException("User not found: " + username);
        }

        return new User(
                userModel.getUsername(),
                userModel.getPassword(),
                userModel.isActive(),
                true, true, true,
                new ArrayList<>()
        );
    }
}