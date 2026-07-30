package com.gym.crm.security;

import com.gym.crm.dao.TraineeDAO;
import com.gym.crm.dao.TrainerDAO;
import com.gym.crm.model.Trainee;
import com.gym.crm.model.Trainer;
import com.gym.crm.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock private TraineeDAO traineeDAO;
    @Mock private TrainerDAO trainerDAO;
    @Mock private LoginAttemptService loginAttemptService;

    private CustomUserDetailsService userDetailsService;

    @BeforeEach
    void setUp() {
        userDetailsService = new CustomUserDetailsService(traineeDAO, trainerDAO, loginAttemptService);
    }

    @Test
    void testLoadUserByUsername_Locked_ThrowsException() {
        when(loginAttemptService.isBlocked("John.Doe")).thenReturn(true);
        assertThrows(LockedException.class, () -> {
            userDetailsService.loadUserByUsername("John.Doe");
        });
    }

    @Test
    void testLoadUserByUsername_TraineeFound() {
        Trainee trainee = new Trainee();
        User user = new User();
        user.setUsername("John.Doe");
        user.setPassword("hashedPass");
        user.setActive(true);
        trainee.setUser(user);

        when(loginAttemptService.isBlocked("John.Doe")).thenReturn(false);
        when(traineeDAO.findByUsername("John.Doe")).thenReturn(trainee);

        UserDetails result = userDetailsService.loadUserByUsername("John.Doe");

        assertNotNull(result);
        assertEquals("John.Doe", result.getUsername());
        assertEquals("hashedPass", result.getPassword());
    }

    @Test
    void testLoadUserByUsername_TrainerFound() {
        Trainer trainer = new Trainer();
        User user = new User();
        user.setUsername("Jane.Smith");
        user.setPassword("hashedPass");
        user.setActive(true);
        trainer.setUser(user);

        when(loginAttemptService.isBlocked("Jane.Smith")).thenReturn(false);
        when(traineeDAO.findByUsername("Jane.Smith")).thenReturn(null);
        when(trainerDAO.findByUsername("Jane.Smith")).thenReturn(trainer);

        UserDetails result = userDetailsService.loadUserByUsername("Jane.Smith");

        assertNotNull(result);
        assertEquals("Jane.Smith", result.getUsername());
    }

    @Test
    void testLoadUserByUsername_NotFound_ThrowsException() {
        when(loginAttemptService.isBlocked("NotFound")).thenReturn(false);
        when(traineeDAO.findByUsername("NotFound")).thenReturn(null);
        when(trainerDAO.findByUsername("NotFound")).thenReturn(null);

        assertThrows(UsernameNotFoundException.class, () -> {
            userDetailsService.loadUserByUsername("NotFound");
        });
    }
}