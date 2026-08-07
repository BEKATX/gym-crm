package com.gym.crm.facade;

import com.gym.crm.model.Trainee;
import com.gym.crm.model.User;
import com.gym.crm.service.TraineeService;
import com.gym.crm.service.TrainerService;
import com.gym.crm.service.TrainingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GymFacadeTest {

    @Mock private TraineeService traineeService;
    @Mock private TrainerService trainerService;
    @Mock private TrainingService trainingService;

    @InjectMocks private GymFacade gymFacade;

    @BeforeEach
    void setUp() {
        gymFacade = new GymFacade(traineeService, trainerService, trainingService);
    }

    @Test
    void testSelectTraineeByUsername_Success() {
        Trainee trainee = new Trainee();
        User user = new User();
        user.setFirstName("John");
        trainee.setUser(user);

        when(traineeService.selectTraineeByUsername("John.Doe")).thenReturn(trainee);

        Trainee result = gymFacade.selectTraineeByUsername("John.Doe");

        assertNotNull(result);
        assertEquals("John", result.getUser().getFirstName());
    }
}