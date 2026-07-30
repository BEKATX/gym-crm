package com.gym.crm.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gym.crm.dto.*;
import com.gym.crm.facade.GymFacade;
import com.gym.crm.model.*;
import com.gym.crm.monitoring.MonitoringService;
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
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class TrainerControllerTest {

    private MockMvc mockMvc;

    @Mock private GymFacade gymFacade;
    @Mock private MonitoringService monitoringService;

    @InjectMocks private TrainerController trainerController;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders.standaloneSetup(trainerController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void testRegisterTrainer_Success() throws Exception {
        TrainerRegistrationRequest request = new TrainerRegistrationRequest();
        request.setFirstName("Jane");
        request.setLastName("Smith");
        request.setSpecialization("Yoga");

        Trainer trainer = new Trainer();
        User user = new User();
        user.setUsername("Jane.Smith");
        user.setRawPassword("pass"); // Mock raw transient password
        trainer.setUser(user);
        TrainingType type = new TrainingType();
        type.setTrainingTypeName("Yoga");
        trainer.setSpecialization(type);

        when(gymFacade.createTrainer(any(Trainer.class))).thenReturn(trainer);
        doNothing().when(monitoringService).incrementRegistrations();

        mockMvc.perform(post("/api/trainers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("Jane.Smith"))
                .andExpect(jsonPath("$.password").value("pass"));

        verify(monitoringService, times(1)).incrementRegistrations();
    }

    @Test
    void testGetProfile_Success() throws Exception {
        Trainer trainer = new Trainer();
        User user = new User();
        user.setFirstName("Jane");
        user.setLastName("Smith");
        user.setActive(true);
        trainer.setUser(user);
        TrainingType type = new TrainingType();
        type.setTrainingTypeName("Yoga");
        trainer.setSpecialization(type);

        when(gymFacade.selectTrainerByUsername("Jane.Smith", "pass", "Jane.Smith")).thenReturn(trainer);

        mockMvc.perform(get("/api/trainers/Jane.Smith")
                        .requestAttr("authenticatedUser", "Jane.Smith")
                        .requestAttr("authenticatedPass", "pass"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Jane"));
    }

    @Test
    void testUpdateProfile_Success() throws Exception {
        TrainerUpdateRequest request = new TrainerUpdateRequest();
        request.setUsername("Jane.Smith");
        request.setFirstName("Jane");
        request.setLastName("Smith");
        request.setIsActive(true);

        Trainer trainer = new Trainer();
        User user = new User();
        user.setUsername("Jane.Smith");
        user.setFirstName("Jane");
        user.setLastName("Smith");
        user.setActive(true);
        trainer.setUser(user);
        TrainingType type = new TrainingType();
        type.setTrainingTypeName("Yoga");
        trainer.setSpecialization(type);

        when(gymFacade.selectTrainerByUsername("Jane.Smith", "pass", "Jane.Smith")).thenReturn(trainer);
        when(gymFacade.updateTrainer(eq("Jane.Smith"), eq("pass"), any(Trainer.class))).thenReturn(trainer);

        mockMvc.perform(put("/api/trainers/Jane.Smith")
                        .requestAttr("authenticatedUser", "Jane.Smith")
                        .requestAttr("authenticatedPass", "pass")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Jane"));
    }

    @Test
    void testToggleStatus() throws Exception {
        StatusRequest request = new StatusRequest();
        request.setIsActive(false);

        doNothing().when(gymFacade).toggleTrainerActivation("Jane.Smith", "pass", "Jane.Smith", false);

        mockMvc.perform(patch("/api/trainers/Jane.Smith/status")
                        .requestAttr("authenticatedUser", "Jane.Smith")
                        .requestAttr("authenticatedPass", "pass")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    void testGetTrainings() throws Exception {
        List<Training> list = new ArrayList<>();
        when(gymFacade.getTrainerTrainings(eq("Jane.Smith"), eq("pass"), eq("Jane.Smith"), any(), any(), any()))
                .thenReturn(list);

        mockMvc.perform(get("/api/trainers/Jane.Smith/trainings")
                        .requestAttr("authenticatedUser", "Jane.Smith")
                        .requestAttr("authenticatedPass", "pass"))
                .andExpect(status().isOk());
    }
}