package com.gym.crm.bdd;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gym.crm.dto.TraineeRegistrationRequest;
import com.gym.crm.dto.RegistrationResponse;
import com.gym.crm.controller.TraineeController;
import com.gym.crm.controller.GlobalExceptionHandler;
import com.gym.crm.facade.GymFacade;
import com.gym.crm.model.Trainee;
import com.gym.crm.model.User;
import com.gym.crm.monitoring.MonitoringService;
import io.cucumber.java.Before;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

public class TraineeStepDefinitions {

    private MockMvc mockMvc;

    @Mock private GymFacade gymFacade;
    @Mock private MonitoringService monitoringService;

    @InjectMocks private TraineeController traineeController;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private MvcResult mvcResult;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders.standaloneSetup(traineeController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @When("I request registration for a trainee with first name {string} and last name {string}")
    public void registerTrainee(String firstName, String lastName) throws Exception {
        Trainee registrationTrainee = new Trainee();
        User user = new User();
        user.setUsername(firstName + "." + lastName);
        user.setRawPassword("tempPass");
        registrationTrainee.setUser(user);

        TraineeRegistrationRequest request = new TraineeRegistrationRequest();
        request.setFirstName(firstName);
        request.setLastName(lastName);

        when(gymFacade.createTrainee(any(Trainee.class))).thenReturn(registrationTrainee);

        mvcResult = mockMvc.perform(post("/api/trainees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andReturn();
    }

    @When("I request registration for a trainee with blank first name")
    public void registerTraineeBlank() throws Exception {
        TraineeRegistrationRequest request = new TraineeRegistrationRequest();
        request.setLastName("Doe");

        mvcResult = mockMvc.perform(post("/api/trainees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andReturn();
    }

    @When("I request profile details for {string} without authorization")
    public void getProfileWithoutAuth(String username) throws Exception {
        // Clears context to simulate an unauthenticated request
        SecurityContextHolder.clearContext();

        // Mocks facade to throw SecurityException (GlobalExceptionHandler converts this to 401 Unauthorized)
        when(gymFacade.selectTraineeByUsername(username)).thenThrow(new SecurityException("Unauthorized access"));

        mvcResult = mockMvc.perform(get("/api/trainees/" + username))
                .andReturn();
    }

    @When("I request profile details for {string} with valid authorization")
    public void getProfileWithAuth(String username) throws Exception {
        // Mock a valid Spring Security Context
        Authentication auth = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(auth);
        when(auth.getName()).thenReturn(username);
        SecurityContextHolder.setContext(securityContext);

        Trainee trainee = new Trainee();
        User user = new User();
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setActive(true);
        trainee.setUser(user);

        when(gymFacade.selectTraineeByUsername(username)).thenReturn(trainee);

        mvcResult = mockMvc.perform(get("/api/trainees/" + username))
                .andReturn();
    }

    @Then("the registration should succeed with status {int}")
    public void verifySuccess(int status) {
        assertEquals(status, mvcResult.getResponse().getStatus());
    }

    @Then("the registration should fail with status {int}")
    public void verifyFailure(int status) {
        assertEquals(status, mvcResult.getResponse().getStatus());
    }

    @Then("the request should fail with status {int}")
    public void verifyRequestFailure(int status) {
        assertEquals(status, mvcResult.getResponse().getStatus());
    }

    @Then("the request should succeed with status {int}")
    public void verifyRequestSuccess(int status) {
        assertEquals(status, mvcResult.getResponse().getStatus());
    }

    @Then("I should receive a valid username {string} and a random password")
    public void verifyResponse(String expectedUsername) throws Exception {
        String content = mvcResult.getResponse().getContentAsString();
        RegistrationResponse response = objectMapper.readValue(content, RegistrationResponse.class);
        assertEquals(expectedUsername, response.getUsername());
        assertNotNull(response.getPassword());
    }
}