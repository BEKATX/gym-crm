package com.gym.crm.dto;

import org.junit.jupiter.api.Test;
import java.util.Date;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class DtoTest {

    @Test
    void testTraineeRegistrationRequest() {
        TraineeRegistrationRequest request = new TraineeRegistrationRequest();
        request.setFirstName("John");
        request.setLastName("Doe");
        Date date = new Date();
        request.setDateOfBirth(date);
        request.setAddress("Addr");

        assertEquals("John", request.getFirstName());
        assertEquals("Doe", request.getLastName());
        assertEquals(date, request.getDateOfBirth());
        assertEquals("Addr", request.getAddress());
    }

    @Test
    void testTrainerRegistrationRequest() {
        TrainerRegistrationRequest request = new TrainerRegistrationRequest();
        request.setFirstName("Jane");
        request.setLastName("Smith");
        request.setSpecialization("Yoga");

        assertEquals("Jane", request.getFirstName());
        assertEquals("Smith", request.getLastName());
        assertEquals("Yoga", request.getSpecialization());
    }

    @Test
    void testChangePasswordRequest() {
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setUsername("user");
        request.setOldPassword("old");
        request.setNewPassword("new");

        assertEquals("user", request.getUsername());
        assertEquals("old", request.getOldPassword());
        assertEquals("new", request.getNewPassword());
    }

    @Test
    void testTraineeUpdateRequest() {
        TraineeUpdateRequest request = new TraineeUpdateRequest();
        request.setUsername("user");
        request.setFirstName("John");
        request.setLastName("Doe");
        Date date = new Date();
        request.setDateOfBirth(date);
        request.setAddress("Addr");
        request.setIsActive(true);

        assertEquals("user", request.getUsername());
        assertEquals("John", request.getFirstName());
        assertEquals("Doe", request.getLastName());
        assertEquals(date, request.getDateOfBirth());
        assertEquals("Addr", request.getAddress());
        assertTrue(request.getIsActive());
    }

    @Test
    void testTrainerUpdateRequest() {
        TrainerUpdateRequest request = new TrainerUpdateRequest();
        request.setUsername("user");
        request.setFirstName("Jane");
        request.setLastName("Smith");
        request.setIsActive(false);

        assertEquals("user", request.getUsername());
        assertEquals("Jane", request.getFirstName());
        assertEquals("Smith", request.getLastName());
        assertFalse(request.getIsActive());
    }

    @Test
    void testTrainingRequest() {
        TrainingRequest request = new TrainingRequest();
        request.setTraineeUsername("John.Doe");
        request.setTrainerUsername("Jane.Smith");
        request.setTrainingName("Yoga");
        Date date = new Date();
        request.setTrainingDate(date);
        request.setTrainingDuration(60);

        assertEquals("John.Doe", request.getTraineeUsername());
        assertEquals("Jane.Smith", request.getTrainerUsername());
        assertEquals("Yoga", request.getTrainingName());
        assertEquals(date, request.getTrainingDate());
        assertEquals(60, request.getTrainingDuration());
    }

    @Test
    void testUpdateTrainersListRequest() {
        UpdateTrainersListRequest request = new UpdateTrainersListRequest();
        List<String> list = List.of("Trainer1");
        request.setTrainerUsernames(list);
        assertEquals(list, request.getTrainerUsernames());
    }

    @Test
    void testRegistrationResponse() {
        RegistrationResponse resp = new RegistrationResponse("uname", "pass");
        assertEquals("uname", resp.getUsername());
        assertEquals("pass", resp.getPassword());
    }

    @Test
    void testTrainerResponse() {
        TrainerResponse resp = new TrainerResponse("uname", "first", "last", "special");
        assertEquals("uname", resp.getUsername());
        assertEquals("first", resp.getFirstName());
        assertEquals("last", resp.getLastName());
        assertEquals("special", resp.getSpecialization());
    }

    @Test
    void testTraineeResponse() {
        TraineeResponse resp = new TraineeResponse("uname", "first", "last");
        assertEquals("uname", resp.getUsername());
        assertEquals("first", resp.getFirstName());
        assertEquals("last", resp.getLastName());
    }

    @Test
    void testTrainerProfileResponse() {
        TrainerProfileResponse resp = new TrainerProfileResponse();
        resp.setFirstName("Jane");
        resp.setLastName("Smith");
        resp.setSpecialization("Yoga");
        resp.setActive(true);
        List<TraineeResponse> list = List.of(new TraineeResponse("u", "f", "l"));
        resp.setTrainees(list);

        assertEquals("Jane", resp.getFirstName());
        assertEquals("Smith", resp.getLastName());
        assertEquals("Yoga", resp.getSpecialization());
        assertTrue(resp.isActive());
        assertEquals(list, resp.getTrainees());
    }

    @Test
    void testTraineeProfileResponse() {
        TraineeProfileResponse resp = new TraineeProfileResponse();
        resp.setFirstName("John");
        resp.setLastName("Doe");
        Date date = new Date();
        resp.setDateOfBirth(date);
        resp.setAddress("Addr");
        resp.setActive(false);
        List<TrainerResponse> list = List.of(new TrainerResponse("u", "f", "l", "s"));
        resp.setTrainers(list);

        assertEquals("John", resp.getFirstName());
        assertEquals("Doe", resp.getLastName());
        assertEquals(date, resp.getDateOfBirth());
        assertEquals("Addr", resp.getAddress());
        assertFalse(resp.isActive());
        assertEquals(list, resp.getTrainers());
    }

    @Test
    void testTrainingResponse() {
        Date date = new Date();
        TrainingResponse resp = new TrainingResponse("Yoga", date, "Group", 60, "Partner");
        assertEquals("Yoga", resp.getTrainingName());
        assertEquals(date, resp.getTrainingDate());
        assertEquals("Group", resp.getTrainingType());
        assertEquals(60, resp.getTrainingDuration());
        assertEquals("Partner", resp.getPartnerName());
    }

    @Test
    void testTrainingTypeResponse() {
        TrainingTypeResponse resp = new TrainingTypeResponse("Yoga", 1L);
        assertEquals("Yoga", resp.getTrainingType());
        assertEquals(1L, resp.getTrainingTypeId());
    }

    @Test
    void testStatusRequest() {
        StatusRequest req = new StatusRequest();
        req.setIsActive(true);
        assertTrue(req.getIsActive());
    }
}