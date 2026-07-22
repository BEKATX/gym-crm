package com.gym.crm;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("local") // Loads application-local.properties for this integration test
class GymCrmSystemApplicationTests {

    @Test
    void contextLoads() {
        // Verifies that the complete Spring Boot environment bootstraps without issues
    }
}