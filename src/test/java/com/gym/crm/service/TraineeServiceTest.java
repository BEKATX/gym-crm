package com.gym.crm.service;

import com.gym.crm.dao.TraineeDAO;
import com.gym.crm.dao.TrainerDAO;
import com.gym.crm.model.Trainee;
import com.gym.crm.model.Trainer;
import com.gym.crm.model.Training;
import com.gym.crm.model.User;
import com.gym.crm.util.ProfileUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TraineeServiceTest {

    @Mock private TraineeDAO traineeDAO;
    @Mock private TrainerDAO trainerDAO;
    @Mock private ProfileUtils profileUtils;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JmsTemplate jmsTemplate;

    @InjectMocks private TraineeService traineeService;

    // KEEP THIS LINE:
    private Trainee sampleTrainee;

    @BeforeEach
    void setUp() throws Exception {
        traineeService.setTraineeDAO(traineeDAO);
        traineeService.setTrainerDAO(trainerDAO);
        traineeService.setProfileUtils(profileUtils);
        traineeService.setPasswordEncoder(passwordEncoder);
        traineeService.setJmsTemplate(jmsTemplate);

        // FIXED: Inject the private workloadQueue field manually using reflection to avoid NullPointer issues
        Field field = TraineeService.class.getDeclaredField("workloadQueue");
        field.setAccessible(true);
        field.set(traineeService, "trainer-workload-queue");

        User user = new User();
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setPassword("oldPass");

        sampleTrainee = new Trainee();
        sampleTrainee.setUser(user);
    }

    @Test
    void testCreateTrainee() {
        when(traineeDAO.findAll()).thenReturn(new ArrayList<>());
        when(trainerDAO.findAll()).thenReturn(new ArrayList<>());
        when(profileUtils.generateUsername(anyString(), anyString(), anyList())).thenReturn("John.Doe");
        when(profileUtils.generatePassword()).thenReturn("randomPass123");
        when(passwordEncoder.encode("randomPass123")).thenReturn("hashedPass");
        when(traineeDAO.save(any(Trainee.class))).thenReturn(sampleTrainee);

        Trainee result = traineeService.createTrainee(sampleTrainee);

        assertNotNull(result);
        assertEquals("John.Doe", result.getUser().getUsername());
        verify(passwordEncoder, times(1)).encode("randomPass123");
    }

    @Test
    void testSelectTraineeByUsername() {
        when(traineeDAO.findByUsername("John.Doe")).thenReturn(sampleTrainee);
        Trainee result = traineeService.selectTraineeByUsername("John.Doe");
        assertNotNull(result);
        assertEquals("John", result.getUser().getFirstName());
    }

    @Test
    void testAuthenticate_Success() {
        sampleTrainee.getUser().setUsername("John.Doe");
        when(traineeDAO.findByUsername("John.Doe")).thenReturn(sampleTrainee);
        when(passwordEncoder.matches("oldPass", sampleTrainee.getUser().getPassword())).thenReturn(true);
        assertTrue(traineeService.authenticate("John.Doe", "oldPass"));
    }

    @Test
    void testAuthenticate_Fail() {
        when(traineeDAO.findByUsername("John.Doe")).thenReturn(null);
        assertFalse(traineeService.authenticate("John.Doe", "wrongPass"));
    }

    @Test
    void testDeleteTraineeByUsername() {
        List<Training> trainings = new ArrayList<>();
        Training t = new Training();
        t.setTrainingDate(new java.util.Date());
        t.setTrainingDuration(60);
        Trainer trainer = new Trainer();
        User trainerUser = new User();
        trainerUser.setUsername("Jane.Smith");
        trainer.setUser(trainerUser);
        t.setTrainer(trainer);
        trainings.add(t);
        sampleTrainee.setTrainings(trainings);

        when(traineeDAO.findByUsername("John.Doe")).thenReturn(sampleTrainee);
        doNothing().when(traineeDAO).delete(sampleTrainee);

        traineeService.deleteTraineeByUsername("John.Doe");

        verify(traineeDAO, times(1)).delete(sampleTrainee);
        verify(jmsTemplate, times(1)).convertAndSend(anyString(), any(), any());
    }

    @Test
    void testDeleteTraineeByUsername_NotFound() {
        when(traineeDAO.findByUsername("NotFound")).thenReturn(null);
        traineeService.deleteTraineeByUsername("NotFound");
        verify(traineeDAO, never()).delete(any());
    }

    @Test
    void testChangePassword() {
        when(traineeDAO.findByUsername("John.Doe")).thenReturn(sampleTrainee);
        when(passwordEncoder.encode("newPass")).thenReturn("hashedNewPass");
        when(traineeDAO.save(sampleTrainee)).thenReturn(sampleTrainee);

        traineeService.changePassword("John.Doe", "newPass");

        assertEquals("hashedNewPass", sampleTrainee.getUser().getPassword());
    }

    @Test
    void testChangePassword_NotFound() {
        when(traineeDAO.findByUsername("NotFound")).thenReturn(null);
        traineeService.changePassword("NotFound", "newPass");
        verify(traineeDAO, never()).save(any());
    }

    @Test
    void testToggleActivation() {
        when(traineeDAO.findByUsername("John.Doe")).thenReturn(sampleTrainee);
        when(traineeDAO.save(sampleTrainee)).thenReturn(sampleTrainee);

        traineeService.toggleActivation("John.Doe", false);

        assertFalse(sampleTrainee.getUser().isActive());
    }

    @Test
    void testToggleActivation_NotFound() {
        when(traineeDAO.findByUsername("NotFound")).thenReturn(null);
        traineeService.toggleActivation("NotFound", false);
        verify(traineeDAO, never()).save(any());
    }

    @Test
    void testGetUnassignedActiveTrainers() {
        List<Trainer> activeTrainers = new ArrayList<>();
        when(traineeDAO.findUnassignedActiveTrainers("John.Doe")).thenReturn(activeTrainers);

        List<Trainer> result = traineeService.getUnassignedActiveTrainers("John.Doe");
        assertNotNull(result);
        verify(traineeDAO, times(1)).findUnassignedActiveTrainers("John.Doe");
    }

    @Test
    void testUpdateTraineeTrainersList() {
        when(traineeDAO.findByUsername("John.Doe")).thenReturn(sampleTrainee);
        Trainer trainer1 = new Trainer();
        when(trainerDAO.findByUsername("Trainer1")).thenReturn(trainer1);
        when(trainerDAO.findByUsername("Trainer2")).thenReturn(null);

        traineeService.updateTraineeTrainersList("John.Doe", List.of("Trainer1", "Trainer2"));

        assertEquals(1, sampleTrainee.getTrainers().size());
        verify(traineeDAO, times(1)).save(sampleTrainee);
    }

    @Test
    void testUpdateTraineeTrainersList_TraineeNotFound() {
        when(traineeDAO.findByUsername("NotFound")).thenReturn(null);
        traineeService.updateTraineeTrainersList("NotFound", List.of("Trainer1"));
        verify(traineeDAO, never()).save(any());
    }
}