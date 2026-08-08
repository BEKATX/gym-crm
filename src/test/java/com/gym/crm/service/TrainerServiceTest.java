package com.gym.crm.service;

import com.gym.crm.dao.TraineeDAO;
import com.gym.crm.dao.TrainerDAO;
import com.gym.crm.dao.TrainingTypeDAO;
import com.gym.crm.model.Trainer;
import com.gym.crm.model.TrainingType;
import com.gym.crm.model.User;
import com.gym.crm.util.ProfileUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TrainerServiceTest {

    @Mock private TrainerDAO trainerDAO;
    @Mock private TraineeDAO traineeDAO;
    @Mock private TrainingTypeDAO trainingTypeDAO; // Mocked
    @Mock private ProfileUtils profileUtils;
    @Mock private PasswordEncoder passwordEncoder;

    @InjectMocks private TrainerService trainerService;

    private Trainer sampleTrainer;

    @BeforeEach
    void setUp() {
        trainerService.setTrainerDAO(trainerDAO);
        trainerService.setTraineeDAO(traineeDAO);
        trainerService.setTrainingTypeDAO(trainingTypeDAO); // Injected
        trainerService.setProfileUtils(profileUtils);
        trainerService.setPasswordEncoder(passwordEncoder);

        User user = new User();
        user.setFirstName("Jane");
        user.setLastName("Smith");
        user.setPassword("oldPass");

        sampleTrainer = new Trainer();
        sampleTrainer.setUser(user);

        TrainingType type = new TrainingType();
        type.setTrainingTypeName("Yoga");
        sampleTrainer.setSpecialization(type);
    }

    @Test
    void testCreateTrainer() {
        when(trainingTypeDAO.findByName("Yoga")).thenReturn(sampleTrainer.getSpecialization());
        when(trainerDAO.findAll()).thenReturn(new ArrayList<>());
        when(traineeDAO.findAll()).thenReturn(new ArrayList<>());
        when(profileUtils.generateUsername(anyString(), anyString(), anyList())).thenReturn("Jane.Smith");
        when(profileUtils.generatePassword()).thenReturn("randomPass123");
        when(passwordEncoder.encode("randomPass123")).thenReturn("hashedPass");
        when(trainerDAO.save(any(Trainer.class))).thenReturn(sampleTrainer);

        Trainer result = trainerService.createTrainer(sampleTrainer);

        assertNotNull(result);
        assertEquals("Jane.Smith", result.getUser().getUsername());
        verify(passwordEncoder, times(1)).encode("randomPass123");
    }

    @Test
    void testSelectTrainerByUsername() {
        when(trainerDAO.findByUsername("Jane.Smith")).thenReturn(sampleTrainer);
        Trainer result = trainerService.selectTrainerByUsername("Jane.Smith");
        assertNotNull(result);
        assertEquals("Jane", result.getUser().getFirstName());
    }

    @Test
    void testAuthenticate_Success() {
        sampleTrainer.getUser().setUsername("Jane.Smith");
        when(trainerDAO.findByUsername("Jane.Smith")).thenReturn(sampleTrainer);
        when(passwordEncoder.matches("oldPass", sampleTrainer.getUser().getPassword())).thenReturn(true);
        assertTrue(trainerService.authenticate("Jane.Smith", "oldPass"));
    }

    @Test
    void testAuthenticate_Fail() {
        when(trainerDAO.findByUsername("Jane.Smith")).thenReturn(null);
        assertFalse(trainerService.authenticate("Jane.Smith", "wrongPass"));
    }

    @Test
    void testUpdateTrainer() {
        when(trainingTypeDAO.findByName("Yoga")).thenReturn(sampleTrainer.getSpecialization());
        when(trainerDAO.save(sampleTrainer)).thenReturn(sampleTrainer);
        Trainer result = trainerService.updateTrainer(sampleTrainer);
        assertNotNull(result);
    }

    @Test
    void testChangePassword() {
        when(trainerDAO.findByUsername("Jane.Smith")).thenReturn(sampleTrainer);
        when(passwordEncoder.encode("newPass")).thenReturn("hashedNewPass");
        when(trainerDAO.save(sampleTrainer)).thenReturn(sampleTrainer);
        trainerService.changePassword("Jane.Smith", "newPass");
        assertEquals("hashedNewPass", sampleTrainer.getUser().getPassword());
    }

    @Test
    void testToggleActivation() {
        when(trainerDAO.findByUsername("Jane.Smith")).thenReturn(sampleTrainer);
        when(trainerDAO.save(sampleTrainer)).thenReturn(sampleTrainer);
        trainerService.toggleActivation("Jane.Smith", false);
        assertFalse(sampleTrainer.getUser().isActive());
    }
}