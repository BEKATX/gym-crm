package com.gym.crm.dao;

import com.gym.crm.model.TrainingType;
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
class TrainingTypeDAOTest {

    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private TrainingTypeDAO trainingTypeDAO;

    @BeforeEach
    void setUp() throws Exception {
        Field field = TrainingTypeDAO.class.getDeclaredField("entityManager");
        field.setAccessible(true);
        field.set(trainingTypeDAO, entityManager);
    }

    @Test
    void testSave() {
        TrainingType type = new TrainingType();
        doNothing().when(entityManager).persist(type);

        TrainingType saved = trainingTypeDAO.save(type);

        assertNotNull(saved);
        verify(entityManager, times(1)).persist(type);
    }

    @Test
    void testSaveUpdate() {
        TrainingType type = new TrainingType();
        type.setId(1L);
        when(entityManager.merge(type)).thenReturn(type);

        TrainingType saved = trainingTypeDAO.save(type);

        assertNotNull(saved);
        verify(entityManager, times(1)).merge(type);
    }

    @Test
    void testFindById() {
        TrainingType type = new TrainingType();
        when(entityManager.find(TrainingType.class, 1L)).thenReturn(type);

        TrainingType result = trainingTypeDAO.findById(1L);

        assertNotNull(result);
    }

    @Test
    void testFindByName() {
        TypedQuery<TrainingType> query = mock(TypedQuery.class);
        List<TrainingType> list = new ArrayList<>();
        when(entityManager.createQuery(anyString(), eq(TrainingType.class))).thenReturn(query);
        when(query.setParameter("name", "Yoga")).thenReturn(query);
        when(query.getResultList()).thenReturn(list);

        TrainingType result = trainingTypeDAO.findByName("Yoga");
        assertNull(result);
    }

    @Test
    void testFindAll() {
        TypedQuery<TrainingType> query = mock(TypedQuery.class);
        List<TrainingType> list = new ArrayList<>();
        when(entityManager.createQuery(anyString(), eq(TrainingType.class))).thenReturn(query);
        when(query.getResultList()).thenReturn(list);

        List<TrainingType> result = trainingTypeDAO.findAll();
        assertSame(list, result);
    }
}