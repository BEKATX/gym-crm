package com.gym.crm.dto;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public class UpdateTrainersListRequest {
    @NotEmpty(message = "Trainer usernames list cannot be empty")
    private List<String> trainerUsernames;

    public List<String> getTrainerUsernames() { return trainerUsernames; }
    public void setTrainerUsernames(List<String> trainerUsernames) { this.trainerUsernames = trainerUsernames; }
}