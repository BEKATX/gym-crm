package com.gym.crm.service;

import com.gym.crm.dao.TraineeDAO;
import com.gym.crm.dao.TrainerDAO;
import com.gym.crm.dao.TrainingDAO;
import com.gym.crm.model.Trainee;
import com.gym.crm.model.Trainer;
import com.gym.crm.model.Training;
import com.gym.crm.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jms.core.JmsTemplate;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrainingServiceTest {

    @Mock private TrainingDAO trainingDAO;
    @Mock private TraineeDAO traineeDAO;
    @Mock private TrainerDAO trainerDAO;
    @Mock private JmsTemplate jmsTemplate;

    @InjectMocks private TrainingService trainingService;

    private Training training;

    @BeforeEach
    void setUp() throws Exception {
        trainingService.setTrainingDAO(trainingDAO);
        trainingService.setTraineeDAO(traineeDAO);
        trainingService.setTrainerDAO(trainerDAO);
        trainingService.setJmsTemplate(jmsTemplate);

        // FIXED: Inject the private workloadQueue field manually using reflection to avoid NullPointer issues
        Field field = TrainingService.class.getDeclaredField("workloadQueue");
        field.setAccessible(true);
        field.set(trainingService, "trainer-workload-queue");

        User traineeUser = new User();
        traineeUser.setUsername("John.Doe");
        Trainee trainee = new Trainee();
        trainee.setUser(traineeUser);

        User trainerUser = new User();
        trainerUser.setUsername("Jane.Smith");
        Trainer trainer = new Trainer();
        trainer.setUser(trainerUser);

        training = new Training();
        training.setId(1L);
        training.setTrainingName("Yoga Class");
        training.setTrainee(trainee);
        training.setTrainer(trainer);
    }

    @Test
    void testCreateTraining() {
        when(traineeDAO.findByUsername("John.Doe")).thenReturn(training.getTrainee());
        when(trainerDAO.findByUsername("Jane.Smith")).thenReturn(training.getTrainer());
        when(trainingDAO.save(training)).thenReturn(training);

        Training result = trainingService.createTraining(training);
        assertNotNull(result);
        verify(trainingDAO, times(1)).save(training);
        verify(jmsTemplate, times(1)).convertAndSend(anyString(), any(Object.class), any());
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