package com.gym.crm.config;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AppConfigTest {

    @Test
    void testAppConfigInstantiation() {
        // Since Spring Boot auto-configures our environment, we just need to ensure AppConfig is ready
        AppConfig config = new AppConfig();
        assertNotNull(config);
    }
}