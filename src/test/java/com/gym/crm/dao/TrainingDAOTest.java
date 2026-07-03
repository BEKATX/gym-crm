package com.gym.crm.dao;

import com.gym.crm.model.Training;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrainingDAOTest {

    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private TrainingDAO trainingDAO;

    @BeforeEach
    void setUp() throws Exception {
        Field field = TrainingDAO.class.getDeclaredField("entityManager");
        field.setAccessible(true);
        field.set(trainingDAO, entityManager);
    }

    @Test
    void testSave() {
        Training training = new Training();
        doNothing().when(entityManager).persist(training);

        Training saved = trainingDAO.save(training);

        assertNotNull(saved);
    }

    @Test
    void testSaveUpdate() {
        Training training = new Training();
        training.setId(1L);
        when(entityManager.merge(training)).thenReturn(training);

        Training saved = trainingDAO.save(training);
        assertNotNull(saved);
    }

    @Test
    void testFindById() {
        Training training = new Training();
        when(entityManager.find(Training.class, 1L)).thenReturn(training);

        Training result = trainingDAO.findById(1L);
        assertNotNull(result);
    }

    @Test
    void testFindAll() {
        TypedQuery<Training> query = mock(TypedQuery.class);
        List<Training> list = new ArrayList<>();
        when(entityManager.createQuery("SELECT t FROM Training t", Training.class)).thenReturn(query);
        when(query.getResultList()).thenReturn(list);

        List<Training> result = trainingDAO.findAll();
        assertSame(list, result);
    }

    @Test
    void testFindTraineeTrainings() {
        TypedQuery<Training> query = mock(TypedQuery.class);
        List<Training> list = new ArrayList<>();
        Date date = new Date();
        when(entityManager.createQuery(anyString(), eq(Training.class))).thenReturn(query);
        when(query.setParameter(anyString(), any())).thenReturn(query);
        when(query.getResultList()).thenReturn(list);

        List<Training> result = trainingDAO.findTraineeTrainings("John.Doe", date, date, "trainer", "type");
        assertSame(list, result);
    }

    @Test
    void testFindTrainerTrainings() {
        TypedQuery<Training> query = mock(TypedQuery.class);
        List<Training> list = new ArrayList<>();
        Date date = new Date();
        when(entityManager.createQuery(anyString(), eq(Training.class))).thenReturn(query);
        when(query.setParameter(anyString(), any())).thenReturn(query);
        when(query.getResultList()).thenReturn(list);

        List<Training> result = trainingDAO.findTrainerTrainings("Jane.Smith", date, date, "trainee");
        assertSame(list, result);
    }
}