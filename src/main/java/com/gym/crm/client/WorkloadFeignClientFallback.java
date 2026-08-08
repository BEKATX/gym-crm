package com.gym.crm.client;

import com.gym.crm.client.dto.TrainerWorkloadRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class WorkloadFeignClientFallback implements WorkloadFeignClient {
    private static final Logger log = LoggerFactory.getLogger(WorkloadFeignClientFallback.class);

    @Override
    public void updateWorkload(TrainerWorkloadRequest request) {
        // Fallback gracefully degrades if workload service is offline (Requirement 6 & Timeout checks)
        log.error("Workload Microservice is currently offline or timed out! Falling back to graceful degradation. Failed action: {}", request.getActionType());
    }
}