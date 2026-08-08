package com.gym.crm.client.dto;

import java.util.Date;

public class TrainerWorkloadRequest {
    private String username;
    private String firstName;
    private String lastName;
    private boolean isActive;
    private Date trainingDate;
    private Integer trainingDuration;
    private String actionType; // "ADD" or "DELETE"

    public TrainerWorkloadRequest(String username, String firstName, String lastName, boolean isActive, Date trainingDate, Integer trainingDuration, String actionType) {
        this.username = username;
        this.firstName = firstName;
        this.lastName = lastName;
        this.isActive = isActive;
        this.trainingDate = trainingDate;
        this.trainingDuration = trainingDuration;
        this.actionType = actionType;
    }

    public String getUsername() { return username; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public boolean isActive() { return isActive; }
    public Date getTrainingDate() { return trainingDate; }
    public Integer getTrainingDuration() { return trainingDuration; }
    public String getActionType() { return actionType; }
}