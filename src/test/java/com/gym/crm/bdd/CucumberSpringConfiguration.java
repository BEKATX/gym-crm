package com.gym.crm.bdd;

import com.gym.crm.GymCrmSystemApplication;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@CucumberContextConfiguration // Tells Cucumber-Spring how to boot your environment
@SpringBootTest(classes = GymCrmSystemApplication.class)
@ActiveProfiles("local")
public class CucumberSpringConfiguration {
    // Left blank. Used strictly to hold the Spring Boot context annotations.
}