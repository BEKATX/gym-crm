package com.gym.crm.config;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AppConfigTest {

    @Test
    void testConfigBeans() {
        AppConfig config = new AppConfig();
        assertNotNull(AppConfig.propertySourcesPlaceholderConfigurer());
    }
}