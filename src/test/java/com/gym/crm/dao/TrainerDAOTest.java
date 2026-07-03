package com.gym.crm.dao;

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
class TrainerDAOTest {

    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private TrainerDAO trainerDAO;

    @BeforeEach
    void setUp() throws Exception {
        Field field = TrainerDAO.class.getDeclaredField("entityManager");
        field.setAccessible(true);
        field.set(trainerDAO, entityManager);
    }

    @Test
    void testSaveNew() {
        Trainer trainer = new Trainer();
        doNothing().when(entityManager).persist(trainer);

        Trainer saved = trainerDAO.save(trainer);

        assertNotNull(saved);
        verify(entityManager, times(1)).persist(trainer);
    }

    @Test
    void testSaveUpdate() {
        Trainer trainer = new Trainer();
        trainer.setId(1L);
        when(entityManager.merge(trainer)).thenReturn(trainer);

        Trainer saved = trainerDAO.save(trainer);
        assertNotNull(saved);
    }

    @Test
    void testFindById() {
        Trainer trainer = new Trainer();
        when(entityManager.find(Trainer.class, 1L)).thenReturn(trainer);

        Trainer result = trainerDAO.findById(1L);
        assertNotNull(result);
    }

    @Test
    void testFindByUsername() {
        TypedQuery<Trainer> query = mock(TypedQuery.class);
        List<Trainer> list = new ArrayList<>();
        when(entityManager.createQuery("SELECT t FROM Trainer t WHERE t.user.username = :username", Trainer.class)).thenReturn(query);
        when(query.setParameter("username", "Jane.Smith")).thenReturn(query);
        when(query.getResultList()).thenReturn(list);

        Trainer result = trainerDAO.findByUsername("Jane.Smith");
        assertNull(result);
    }

    @Test
    void testFindAll() {
        TypedQuery<Trainer> query = mock(TypedQuery.class);
        List<Trainer> list = new ArrayList<>();
        when(entityManager.createQuery("SELECT t FROM Trainer t", Trainer.class)).thenReturn(query);
        when(query.getResultList()).thenReturn(list);

        List<Trainer> result = trainerDAO.findAll();
        assertSame(list, result);
    }
}