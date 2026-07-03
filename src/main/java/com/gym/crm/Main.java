package com.gym.crm;

import com.gym.crm.config.AppConfig;
import com.gym.crm.facade.GymFacade;
import com.gym.crm.model.Trainee;
import com.gym.crm.service.TraineeService;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class Main {
    public static void main(String[] args) {
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class);

        System.out.println("=================================================");
        System.out.println("Spring Core + Hibernate CRM Application Started Successfully!");

        TraineeService traineeService = context.getBean(TraineeService.class);

        // Let's inspect what got loaded into your H2 database
        System.out.println("--- Inspecting Database Trainees ---");
        traineeService.selectTraineeByUsername("John.Doe"); // Just a probe

        // This is safe because we can access the service layer directly for debugging
        Trainee firstTrainee = traineeService.selectTraineeByUsername("John.Doe");
        if (firstTrainee != null) {
            System.out.println("Found Trainee in DB!");
            System.out.println("Username: " + firstTrainee.getUser().getUsername());
            System.out.println("Password: " + firstTrainee.getUser().getPassword());

            // Now, let's test the secure GymFacade with the exact credentials found
            System.out.println("\n--- Testing GymFacade Secure Gateway ---");
            GymFacade facade = context.getBean(GymFacade.class);
            Trainee secureTrainee = facade.selectTraineeByUsername(
                    firstTrainee.getUser().getUsername(),
                    firstTrainee.getUser().getPassword(),
                    firstTrainee.getUser().getUsername()
            );
            System.out.println("Successfully authenticated via Facade!");
            System.out.println("Name: " + secureTrainee.getUser().getFirstName() + " " + secureTrainee.getUser().getLastName());
        } else {
            System.out.println("Database is currently empty. Make sure your data.csv is populated.");
        }

        System.out.println("=================================================");
        context.close();
    }
}