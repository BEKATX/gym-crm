package com.gym.crm.config;

import com.gym.crm.dao.TraineeDAO;
import com.gym.crm.dao.TrainingTypeDAO;
import com.gym.crm.model.Trainee;
import com.gym.crm.model.TrainingType;
import com.gym.crm.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder; // Added
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallbackWithoutResult;
import org.springframework.transaction.support.TransactionTemplate;


import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;

@Component
public class StorageInitializationPostProcessor implements BeanPostProcessor, ApplicationContextAware {
    private static final Logger log = LoggerFactory.getLogger(StorageInitializationPostProcessor.class);

    private ApplicationContext context;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.context = applicationContext; // Capture context to fetch beans lazily
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        // Trigger initialization only when the gymFacade is fully ready (bypasses all Boot lifecycle conflicts)
        if ("gymFacade".equals(beanName)) {
            // LAZY FETCH PROPERTY: Bypasses early-boot @Value placeholder resolution conflicts
            Environment env = context.getEnvironment();
            String initFilePath = env.getProperty("storage.init.file", "data.csv");

            log.info("Initializing relational database from file: {}", initFilePath);

            PlatformTransactionManager transactionManager = context.getBean(PlatformTransactionManager.class);
            TraineeDAO traineeDAO = context.getBean(TraineeDAO.class);
            TrainingTypeDAO trainingTypeDAO = context.getBean(TrainingTypeDAO.class);
            PasswordEncoder passwordEncoder = context.getBean(PasswordEncoder.class); // Lazy fetch (resolves early boot lockouts)

            TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
            transactionTemplate.execute(new TransactionCallbackWithoutResult() {
                @Override
                protected void doInTransactionWithoutResult(TransactionStatus status) {
                    try {
                        // 1. Load default training types
                        if (trainingTypeDAO.findAll().isEmpty()) {
                            String[] types = {"Yoga", "Fitness", "Zumba", "Cardio", "Strength"};
                            for (String typeName : types) {
                                TrainingType type = new TrainingType();
                                type.setTrainingTypeName(typeName);
                                trainingTypeDAO.save(type);
                            }
                        }

                        // 2. Load Trainees from CSV
                        if (traineeDAO.findAll().isEmpty()) {
                            InputStream is = getClass().getClassLoader().getResourceAsStream(initFilePath);
                            if (is != null) {
                                BufferedReader reader = new BufferedReader(new InputStreamReader(is));
                                String line;
                                while ((line = reader.readLine()) != null) {
                                    String[] parts = line.split(",");
                                    if (parts.length == 2) {
                                        User user = new User();
                                        user.setFirstName(parts[0].trim());
                                        user.setLastName(parts[1].trim());
                                        user.setUsername(parts[0].trim() + "." + parts[1].trim());

                                        // FIXED: Hash the initial password with BCrypt so Spring Security can authenticate it (Resolves 401)
                                        user.setPassword(passwordEncoder.encode("initPass123"));
                                        user.setActive(true);

                                        Trainee trainee = new Trainee();
                                        trainee.setUser(user);
                                        traineeDAO.save(trainee);
                                    }
                                }
                                reader.close();
                                log.info("Successfully populated database with initial trainees.");
                            }
                        }
                    } catch (Exception e) {
                        log.error("Failed to load initial data", e);
                    }
                }
            });
        }
        return bean;
    }
}