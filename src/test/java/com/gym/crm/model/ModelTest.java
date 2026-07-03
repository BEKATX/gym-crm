package com.gym.crm.model;

import org.junit.jupiter.api.Test;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;

class ModelTest {

    @Test
    void testModelGettersAndSetters() {
        // User
        User user = new User();
        user.setId(1L);
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setUsername("John.Doe");
        user.setPassword("pass");
        user.setActive(true);

        assertEquals(1L, user.getId());
        assertEquals("John", user.getFirstName());
        assertEquals("Doe", user.getLastName());
        assertEquals("John.Doe", user.getUsername());
        assertEquals("pass", user.getPassword());
        assertTrue(user.isActive());

        // Trainee
        Trainee trainee = new Trainee();
        trainee.setId(2L);
        Date dob = new Date();
        trainee.setDateOfBirth(dob);
        trainee.setAddress("123 Main St");
        trainee.setUser(user);

        assertEquals(2L, trainee.getId());
        assertEquals(dob, trainee.getDateOfBirth());
        assertEquals("123 Main St", trainee.getAddress());
        assertEquals(user, trainee.getUser());

        // Trainer
        Trainer trainer = new Trainer();
        trainer.setId(3L);
        TrainingType spec = new TrainingType();
        trainer.setSpecialization(spec);
        trainer.setUser(user);

        assertEquals(3L, trainer.getId());
        assertEquals(spec, trainer.getSpecialization());
        assertEquals(user, trainer.getUser());

        // Training
        Training training = new Training();
        training.setId(4L);
        training.setTrainee(trainee);
        training.setTrainer(trainer);
        training.setTrainingName("Yoga");
        training.setTrainingType(spec);
        Date tDate = new Date();
        training.setTrainingDate(tDate);
        training.setTrainingDuration(60);

        assertEquals(4L, training.getId());
        assertEquals(trainee, training.getTrainee());
        assertEquals(trainer, training.getTrainer());
        assertEquals("Yoga", training.getTrainingName());
        assertEquals(spec, training.getTrainingType());
        assertEquals(tDate, training.getTrainingDate());
        assertEquals(60, training.getTrainingDuration());
    }
}