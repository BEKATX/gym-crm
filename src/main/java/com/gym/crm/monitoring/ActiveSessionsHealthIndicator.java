package com.gym.crm.monitoring;

import com.gym.crm.dao.TraineeDAO;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
public class ActiveSessionsHealthIndicator implements HealthIndicator {

    private final TraineeDAO traineeDAO;

    public ActiveSessionsHealthIndicator(TraineeDAO traineeDAO) {
        this.traineeDAO = traineeDAO;
    }

    @Override
    public Health health() {
        long traineeCount = traineeDAO.findAll().size();
        long maxCapacity = 1000;

        if (traineeCount < maxCapacity) {
            return Health.up()
                    .withDetail("currentTrainees", traineeCount)
                    .withDetail("maxCapacity", maxCapacity)
                    .withDetail("status", "Gym CRM capacity bounds are optimal.")
                    .build();
        }
        return Health.down().withDetail("error", "Gym Capacity Limit Reached!").build();
    }
}