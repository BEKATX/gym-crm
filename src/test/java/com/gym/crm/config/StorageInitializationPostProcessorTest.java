package com.gym.crm.config;

import com.gym.crm.dao.TraineeDAO;
import com.gym.crm.dao.TrainingTypeDAO;
import com.gym.crm.facade.GymFacade;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationContext;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import java.lang.reflect.Field;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StorageInitializationPostProcessorTest {

    @Mock private TraineeDAO traineeDAO;
    @Mock private TrainingTypeDAO trainingTypeDAO;
    @Mock private PlatformTransactionManager transactionManager;
    @Mock private TransactionStatus transactionStatus;
    @Mock private ApplicationContext context;
    @Mock private GymFacade gymFacade;

    @InjectMocks
    private StorageInitializationPostProcessor postProcessor;

    @Test
    void testPostProcessorLoadsFile() throws Exception {
        // Set properties manually via reflection
        Field pathField = StorageInitializationPostProcessor.class.getDeclaredField("initFilePath");
        pathField.setAccessible(true);
        pathField.set(postProcessor, "data.csv");

        Field contextField = StorageInitializationPostProcessor.class.getDeclaredField("context");
        contextField.setAccessible(true);
        contextField.set(postProcessor, context);

        // Mock lazy lookups from context
        when(context.getBean(PlatformTransactionManager.class)).thenReturn(transactionManager);
        when(context.getBean(TraineeDAO.class)).thenReturn(traineeDAO);
        when(context.getBean(TrainingTypeDAO.class)).thenReturn(trainingTypeDAO);

        when(transactionManager.getTransaction(any())).thenReturn(transactionStatus);
        when(trainingTypeDAO.findAll()).thenReturn(new ArrayList<>());
        when(traineeDAO.findAll()).thenReturn(new ArrayList<>());

        Object returnedBean = postProcessor.postProcessAfterInitialization(gymFacade, "gymFacade");

        assertSame(gymFacade, returnedBean);
        verify(trainingTypeDAO, atLeastOnce()).findAll();
        verify(traineeDAO, atLeastOnce()).findAll();
    }

    @Test
    void testPostProcessorIgnoresOtherBeans() {
        Object dummyBean = new Object();
        Object returnedBean = postProcessor.postProcessAfterInitialization(dummyBean, "otherBean");
        assertSame(dummyBean, returnedBean);
    }
}