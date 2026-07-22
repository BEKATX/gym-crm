package com.gym.crm.monitoring;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Service;

@Service
public class MonitoringService {

    private final Counter registrationCounter;
    private final Counter loginAttemptsCounter;

    public MonitoringService(MeterRegistry meterRegistry) {
        // Metric 1: Total registration attempts
        this.registrationCounter = Counter.builder("gym_crm_registrations_total")
                .description("Total number of trainee and trainer registrations")
                .register(meterRegistry);

        // Metric 2: Total authentication attempts
        this.loginAttemptsCounter = Counter.builder("gym_crm_login_attempts_total")
                .description("Total number of user login authentication attempts")
                .register(meterRegistry);
    }

    public void incrementRegistrations() {
        registrationCounter.increment();
    }

    public void incrementLoginAttempts() {
        loginAttemptsCounter.increment();
    }
}