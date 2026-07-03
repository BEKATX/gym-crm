package com.gym.crm.facade;

import com.gym.crm.model.*;
import com.gym.crm.service.TraineeService;
import com.gym.crm.service.TrainerService;
import com.gym.crm.service.TrainingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GymFacadeTest {

    @Mock private TraineeService traineeService;
    @Mock private TrainerService trainerService;
    @Mock private TrainingService trainingService;

    @InjectMocks private GymFacade gymFacade;

    private String authUser = "John.Doe";
    private String authPass = "pass123";

    @BeforeEach
    void setUp() {
        gymFacade = new GymFacade(traineeService, trainerService, trainingService);
    }

    @Test
    void testCreateTrainer() {
        Trainer trainer = new Trainer();
        when(trainerService.createTrainer(trainer)).thenReturn(trainer);
        Trainer result = gymFacade.createTrainer(trainer);
        assertSame(trainer, result);
    }

    @Test
    void testCreateTrainee() {
        Trainee trainee = new Trainee();
        when(traineeService.createTrainee(trainee)).thenReturn(trainee);
        Trainee result = gymFacade.createTrainee(trainee);
        assertSame(trainee, result);
    }

    @Test
    void testAuthenticateUser() {
        when(traineeService.authenticate(authUser, authPass)).thenReturn(true);
        assertTrue(gymFacade.authenticateUser(authUser, authPass));
    }

    @Test
    void testSelectTraineeByUsername_Success() {
        Trainee trainee = new Trainee();
        User user = new User();
        user.setFirstName("John");
        trainee.setUser(user);

        when(traineeService.authenticate(authUser, authPass)).thenReturn(true);
        when(traineeService.selectTraineeByUsername("John.Doe")).thenReturn(trainee);

        Trainee result = gymFacade.selectTraineeByUsername(authUser, authPass, "John.Doe");

        assertNotNull(result);
        assertEquals("John", result.getUser().getFirstName());
    }

    @Test
    void testSelectTraineeAuthenticationFails() {
        when(traineeService.authenticate("wrongUser", "wrongPass")).thenReturn(false);
        when(trainerService.authenticate("wrongUser", "wrongPass")).thenReturn(false);

        assertThrows(SecurityException.class, () -> {
            gymFacade.selectTraineeByUsername("wrongUser", "wrongPass", "targetUser");
        });
    }

    @Test
    void testChangeTraineePassword() {
        when(traineeService.authenticate(authUser, authPass)).thenReturn(true);
        doNothing().when(traineeService).changePassword(authUser, "newPass");

        assertDoesNotThrow(() -> gymFacade.changeTraineePassword(authUser, authPass, "newPass"));
    }

    @Test
    void testChangeTrainerPassword() {
        when(traineeService.authenticate(authUser, authPass)).thenReturn(true);
        doNothing().when(trainerService).changePassword(authUser, "newPass");

        assertDoesNotThrow(() -> gymFacade.changeTrainerPassword(authUser, authPass, "newPass"));
    }

    @Test
    void testUpdateTrainer() {
        Trainer trainer = new Trainer();
        when(traineeService.authenticate(authUser, authPass)).thenReturn(true);
        when(trainerService.updateTrainer(trainer)).thenReturn(trainer);

        Trainer result = gymFacade.updateTrainer(authUser, authPass, trainer);
        assertSame(trainer, result);
    }

    @Test
    void testUpdateTrainee() {
        Trainee trainee = new Trainee();
        when(traineeService.authenticate(authUser, authPass)).thenReturn(true);
        when(traineeService.updateTrainee(trainee)).thenReturn(trainee);

        Trainee result = gymFacade.updateTrainee(authUser, authPass, trainee);
        assertSame(trainee, result);
    }

    @Test
    void testToggleTraineeActivation() {
        when(traineeService.authenticate(authUser, authPass)).thenReturn(true);
        doNothing().when(traineeService).toggleActivation("target", true);

        assertDoesNotThrow(() -> gymFacade.toggleTraineeActivation(authUser, authPass, "target", true));
    }

    @Test
    void testToggleTrainerActivation() {
        when(traineeService.authenticate(authUser, authPass)).thenReturn(true);
        doNothing().when(trainerService).toggleActivation("target", true);

        assertDoesNotThrow(() -> gymFacade.toggleTrainerActivation(authUser, authPass, "target", true));
    }

    @Test
    void testDeleteTrainee() {
        when(traineeService.authenticate(authUser, authPass)).thenReturn(true);
        doNothing().when(traineeService).deleteTraineeByUsername("target");

        assertDoesNotThrow(() -> gymFacade.deleteTrainee(authUser, authPass, "target"));
    }

    @Test
    void testGetTraineeTrainings() {
        List<Training> list = new ArrayList<>();
        Date date = new Date();
        when(traineeService.authenticate(authUser, authPass)).thenReturn(true);
        when(trainingService.getTraineeTrainings("target", date, date, "trainer", "type")).thenReturn(list);

        List<Training> result = gymFacade.getTraineeTrainings(authUser, authPass, "target", date, date, "trainer", "type");
        assertSame(list, result);
    }

    @Test
    void testGetTrainerTrainings() {
        List<Training> list = new ArrayList<>();
        Date date = new Date();
        when(traineeService.authenticate(authUser, authPass)).thenReturn(true);
        when(trainingService.getTrainerTrainings("target", date, date, "trainee")).thenReturn(list);

        List<Training> result = gymFacade.getTrainerTrainings(authUser, authPass, "target", date, date, "trainee");
        assertSame(list, result);
    }

    @Test
    void testCreateTraining() {
        Training training = new Training();
        when(traineeService.authenticate(authUser, authPass)).thenReturn(true);
        when(trainingService.createTraining(training)).thenReturn(training);

        Training result = gymFacade.createTraining(authUser, authPass, training);
        assertSame(training, result);
    }

    @Test
    void testGetUnassignedActiveTrainers() {
        List<Trainer> list = new ArrayList<>();
        when(traineeService.authenticate(authUser, authPass)).thenReturn(true);
        when(traineeService.getUnassignedActiveTrainers("target")).thenReturn(list);

        List<Trainer> result = gymFacade.getUnassignedActiveTrainers(authUser, authPass, "target");
        assertSame(list, result);
    }

    @Test
    void testUpdateTraineeTrainersList() {
        List<String> trainers = List.of("T1", "T2");
        when(traineeService.authenticate(authUser, authPass)).thenReturn(true);
        doNothing().when(traineeService).updateTraineeTrainersList("target", trainers);

        assertDoesNotThrow(() -> gymFacade.updateTraineeTrainersList(authUser, authPass, "target", trainers));
    }
}