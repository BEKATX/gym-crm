package com.gym.crm.service;

import com.gym.crm.dao.TraineeDAO;
import com.gym.crm.dao.TrainerDAO;
import com.gym.crm.dao.TrainingDAO;
import com.gym.crm.dao.TrainingTypeDAO;
import com.gym.crm.model.*;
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
class TrainingServiceTest {

    @Mock private TrainingDAO trainingDAO;
    @Mock private TraineeDAO traineeDAO;
    @Mock private TrainerDAO trainerDAO;
    @Mock private TrainingTypeDAO trainingTypeDAO;

    @InjectMocks private TrainingService trainingService;

    private Training training;

    @BeforeEach
    void setUp() {
        trainingService.setTrainingDAO(trainingDAO);
        trainingService.setTraineeDAO(traineeDAO);
        trainingService.setTrainerDAO(trainerDAO);
        trainingService.setTrainingTypeDAO(trainingTypeDAO);

        User traineeUser = new User();
        traineeUser.setUsername("John.Doe");
        Trainee trainee = new Trainee();
        trainee.setUser(traineeUser);

        User trainerUser = new User();
        trainerUser.setUsername("Jane.Smith");
        Trainer trainer = new Trainer();
        trainer.setUser(trainerUser);

        TrainingType type = new TrainingType();
        type.setTrainingTypeName("Yoga");

        training = new Training();
        training.setId(1L);
        training.setTrainingName("Yoga Class");
        training.setTrainee(trainee);
        training.setTrainer(trainer);
        training.setTrainingType(type);
    }

    @Test
    void testCreateTraining() {
        when(traineeDAO.findByUsername("John.Doe")).thenReturn(training.getTrainee());
        when(trainerDAO.findByUsername("Jane.Smith")).thenReturn(training.getTrainer());
        when(trainingTypeDAO.findByName("Yoga")).thenReturn(training.getTrainingType());
        when(trainingDAO.save(training)).thenReturn(training);

        Training result = trainingService.createTraining(training);
        assertNotNull(result);
        verify(trainingDAO, times(1)).save(training);
    }

    @Test
    void testCreateTraining_InvalidAssociations_ThrowsException() {
        when(traineeDAO.findByUsername("John.Doe")).thenReturn(null);
        assertThrows(IllegalArgumentException.class, () -> {
            trainingService.createTraining(training);
        });
    }

    @Test
    void testGetTraineeTrainings() {
        List<Training> list = new ArrayList<>();
        Date date = new Date();
        when(trainingDAO.findTraineeTrainings("John.Doe", date, date, "trainer", "type")).thenReturn(list);

        List<Training> result = trainingService.getTraineeTrainings("John.Doe", date, date, "trainer", "type");
        assertSame(list, result);
    }

    @Test
    void testGetTrainerTrainings() {
        List<Training> list = new ArrayList<>();
        Date date = new Date();
        when(trainingDAO.findTrainerTrainings("Jane.Smith", date, date, "trainee")).thenReturn(list);

        List<Training> result = trainingService.getTrainerTrainings("Jane.Smith", date, date, "trainee");
        assertSame(list, result);
    }
}