package com.gym.crm.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gym.crm.dto.*;
import com.gym.crm.facade.GymFacade;
import com.gym.crm.model.Trainee;
import com.gym.crm.model.Trainer;
import com.gym.crm.model.Training;
import com.gym.crm.model.User;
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
import java.util.Date;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class TraineeControllerTest {

    private MockMvc mockMvc;

    @Mock private GymFacade gymFacade;
    @Mock private MonitoringService monitoringService;

    @InjectMocks private TraineeController traineeController;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders.standaloneSetup(traineeController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void testRegisterTrainee_Success() throws Exception {
        TraineeRegistrationRequest request = new TraineeRegistrationRequest();
        request.setFirstName("John");
        request.setLastName("Doe");

        Trainee trainee = new Trainee();
        User user = new User();
        user.setUsername("John.Doe");
        user.setRawPassword("pass"); // Mock raw transient password
        trainee.setUser(user);

        when(gymFacade.createTrainee(any(Trainee.class))).thenReturn(trainee);
        doNothing().when(monitoringService).incrementRegistrations();

        mockMvc.perform(post("/api/trainees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("John.Doe"))
                .andExpect(jsonPath("$.password").value("pass"));

        verify(monitoringService, times(1)).incrementRegistrations();
    }

    @Test
    void testRegisterTrainee_ValidationFail_ReturnsBadRequest() throws Exception {
        TraineeRegistrationRequest request = new TraineeRegistrationRequest();

        mockMvc.perform(post("/api/trainees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testGetProfile_Success() throws Exception {
        Trainee trainee = new Trainee();
        User user = new User();
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setActive(true);
        trainee.setUser(user);

        when(gymFacade.selectTraineeByUsername("John.Doe", "pass", "John.Doe")).thenReturn(trainee);

        mockMvc.perform(get("/api/trainees/John.Doe")
                        .requestAttr("authenticatedUser", "John.Doe")
                        .requestAttr("authenticatedPass", "pass"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("John"));
    }

    @Test
    void testUpdateProfile_Success() throws Exception {
        TraineeUpdateRequest request = new TraineeUpdateRequest();
        request.setUsername("John.Doe");
        request.setFirstName("John");
        request.setLastName("Doe");
        request.setIsActive(true);

        Trainee trainee = new Trainee();
        User user = new User();
        user.setUsername("John.Doe");
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setActive(true);
        trainee.setUser(user);

        when(gymFacade.selectTraineeByUsername("John.Doe", "pass", "John.Doe")).thenReturn(trainee);
        when(gymFacade.updateTrainee(eq("John.Doe"), eq("pass"), any(Trainee.class))).thenReturn(trainee);

        mockMvc.perform(put("/api/trainees/John.Doe")
                        .requestAttr("authenticatedUser", "John.Doe")
                        .requestAttr("authenticatedPass", "pass")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("John"));
    }

    @Test
    void testDeleteProfile() throws Exception {
        doNothing().when(gymFacade).deleteTrainee("John.Doe", "pass", "John.Doe");

        mockMvc.perform(delete("/api/trainees/John.Doe")
                        .requestAttr("authenticatedUser", "John.Doe")
                        .requestAttr("authenticatedPass", "pass"))
                .andExpect(status().isOk());
    }

    @Test
    void testToggleStatus() throws Exception {
        StatusRequest request = new StatusRequest();
        request.setIsActive(false);

        doNothing().when(gymFacade).toggleTraineeActivation("John.Doe", "pass", "John.Doe", false);

        mockMvc.perform(patch("/api/trainees/John.Doe/status")
                        .requestAttr("authenticatedUser", "John.Doe")
                        .requestAttr("authenticatedPass", "pass")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    void testGetUnassignedTrainers() throws Exception {
        List<Trainer> unassigned = new ArrayList<>();
        when(gymFacade.getUnassignedActiveTrainers("John.Doe", "pass", "John.Doe")).thenReturn(unassigned);

        mockMvc.perform(get("/api/trainees/John.Doe/unassigned-trainers")
                        .requestAttr("authenticatedUser", "John.Doe")
                        .requestAttr("authenticatedPass", "pass"))
                .andExpect(status().isOk());
    }

    @Test
    void testUpdateTrainersList() throws Exception {
        UpdateTrainersListRequest request = new UpdateTrainersListRequest();
        request.setTrainerUsernames(List.of("Jane.Smith"));

        Trainee trainee = new Trainee();
        User user = new User();
        user.setUsername("John.Doe");
        trainee.setUser(user);

        doNothing().when(gymFacade).updateTraineeTrainersList("John.Doe", "pass", "John.Doe", List.of("Jane.Smith"));
        when(gymFacade.selectTraineeByUsername("John.Doe", "pass", "John.Doe")).thenReturn(trainee);

        mockMvc.perform(put("/api/trainees/John.Doe/trainers")
                        .requestAttr("authenticatedUser", "John.Doe")
                        .requestAttr("authenticatedPass", "pass")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    void testGetTrainings() throws Exception {
        List<Training> trainings = new ArrayList<>();
        when(gymFacade.getTraineeTrainings(eq("John.Doe"), eq("pass"), eq("John.Doe"), any(), any(), any(), any()))
                .thenReturn(trainings);

        mockMvc.perform(get("/api/trainees/John.Doe/trainings")
                        .requestAttr("authenticatedUser", "John.Doe")
                        .requestAttr("authenticatedPass", "pass"))
                .andExpect(status().isOk());
    }
}