package com.gym.crm.client;

import com.gym.crm.client.dto.TrainerWorkloadRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

// Fulfills Requirement 4 (Feign Client) & Requirement 6 (Circuit Breaker fallback)
@FeignClient(name = "gym-crm-workload-service", fallback = WorkloadFeignClientFallback.class)
public interface WorkloadFeignClient {

    @PostMapping("/api/workload")
    void updateWorkload(@RequestBody TrainerWorkloadRequest request);
}