package com.gym.crm.dao;

import com.gym.crm.model.Trainee;
import com.gym.crm.model.Trainer;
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
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TraineeDAOTest {

    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private TraineeDAO traineeDAO;

    @BeforeEach
    void setUp() throws Exception {
        Field field = TraineeDAO.class.getDeclaredField("entityManager");
        field.setAccessible(true);
        field.set(traineeDAO, entityManager);
    }

    @Test
    void testSaveNew() {
        Trainee trainee = new Trainee();
        doNothing().when(entityManager).persist(trainee);

        Trainee saved = traineeDAO.save(trainee);

        assertNotNull(saved);
        verify(entityManager, times(1)).persist(trainee);
    }

    @Test
    void testSaveUpdate() {
        Trainee trainee = new Trainee();
        trainee.setId(1L);
        when(entityManager.merge(trainee)).thenReturn(trainee);

        Trainee saved = traineeDAO.save(trainee);

        assertNotNull(saved);
        verify(entityManager, times(1)).merge(trainee);
    }

    @Test
    void testFindById() {
        Trainee trainee = new Trainee();
        when(entityManager.find(Trainee.class, 1L)).thenReturn(trainee);

        Trainee result = traineeDAO.findById(1L);

        assertNotNull(result);
        verify(entityManager, times(1)).find(Trainee.class, 1L);
    }

    @Test
    void testDelete() {
        Trainee trainee = new Trainee();
        when(entityManager.contains(trainee)).thenReturn(true);
        doNothing().when(entityManager).remove(trainee);

        traineeDAO.delete(trainee);

        verify(entityManager, times(1)).remove(trainee);
    }

    @Test
    void testFindUnassignedActiveTrainers() {
        TypedQuery<Trainer> query = mock(TypedQuery.class);
        List<Trainer> activeTrainers = new ArrayList<>();
        when(entityManager.createQuery(anyString(), eq(Trainer.class))).thenReturn(query);
        when(query.setParameter("username", "John.Doe")).thenReturn(query);
        when(query.getResultList()).thenReturn(activeTrainers);

        List<Trainer> result = traineeDAO.findUnassignedActiveTrainers("John.Doe");

        assertNotNull(result);
    }
}