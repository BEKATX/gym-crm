package com.gym.crm.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gym.crm.dao.TrainingTypeDAO;
import com.gym.crm.dto.TrainingRequest;
import com.gym.crm.facade.GymFacade;
import com.gym.crm.model.Training;
import com.gym.crm.model.TrainingType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class TrainingControllerTest {

    private MockMvc mockMvc;

    @Mock private GymFacade gymFacade;
    @Mock private TrainingTypeDAO trainingTypeDAO;

    @InjectMocks private TrainingController trainingController;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders.standaloneSetup(trainingController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void testAddTraining_Success() throws Exception {
        TrainingRequest request = new TrainingRequest();
        request.setTraineeUsername("John.Doe");
        request.setTrainerUsername("Jane.Smith");
        request.setTrainingName("Yoga Class");
        request.setTrainingDate(new Date());
        request.setTrainingDuration(60);

        when(gymFacade.createTraining(eq("user"), eq("pass"), any(Training.class))).thenReturn(new Training());

        mockMvc.perform(post("/api/trainings")
                        .requestAttr("authenticatedUser", "user")
                        .requestAttr("authenticatedPass", "pass")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    void testGetTrainingTypes() throws Exception {
        List<TrainingType> list = new ArrayList<>();
        TrainingType type = new TrainingType();
        type.setId(1L);
        type.setTrainingTypeName("Yoga");
        list.add(type);

        when(trainingTypeDAO.findAll()).thenReturn(list);

        mockMvc.perform(get("/api/training-types")
                        .requestAttr("authenticatedUser", "user")
                        .requestAttr("authenticatedPass", "pass"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].trainingType").value("Yoga"));
    }
}