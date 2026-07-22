package com.gym.crm.monitoring;

import com.gym.crm.dao.TraineeDAO;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.Status;

import javax.sql.DataSource;
import java.sql.Connection;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MonitoringTest {

    @Mock private DataSource dataSource;
    @Mock private Connection connection;
    @Mock private TraineeDAO traineeDAO;

    @Test
    void testDatabaseHealthIndicator_UP() throws Exception {
        DatabaseHealthIndicator indicator = new DatabaseHealthIndicator(dataSource);
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.isValid(2)).thenReturn(true);

        Health health = indicator.health();

        assertEquals(Status.UP, health.getStatus());
        assertEquals("Gym CRM relational instance is responsive", health.getDetails().get("database"));
    }

    @Test
    void testDatabaseHealthIndicator_DOWN() throws Exception {
        DatabaseHealthIndicator indicator = new DatabaseHealthIndicator(dataSource);
        when(dataSource.getConnection()).thenThrow(new RuntimeException("Connection error"));

        Health health = indicator.health();

        assertEquals(Status.DOWN, health.getStatus());
    }

    @Test
    void testActiveSessionsHealthIndicator_UP() {
        ActiveSessionsHealthIndicator indicator = new ActiveSessionsHealthIndicator(traineeDAO);
        when(traineeDAO.findAll()).thenReturn(new ArrayList<>());

        Health health = indicator.health();

        assertEquals(Status.UP, health.getStatus());
    }

    @Test
    void testMonitoringService() {
        SimpleMeterRegistry meterRegistry = new SimpleMeterRegistry();
        MonitoringService service = new MonitoringService(meterRegistry);

        service.incrementRegistrations();
        service.incrementLoginAttempts();

        assertEquals(1.0, meterRegistry.get("gym_crm_registrations_total").counter().count());
        assertEquals(1.0, meterRegistry.get("gym_crm_login_attempts_total").counter().count());
    }
}