package com.gym.crm.dto;

import java.util.Date;

public class TrainingResponse {
    private String trainingName;
    private Date trainingDate;
    private String trainingType;
    private Integer trainingDuration;
    private String partnerName; // Trainee name for Trainer list, Trainer name for Trainee list

    public TrainingResponse(String trainingName, Date trainingDate, String trainingType, Integer trainingDuration, String partnerName) {
        this.trainingName = trainingName;
        this.trainingDate = trainingDate;
        this.trainingType = trainingType;
        this.trainingDuration = trainingDuration;
        this.partnerName = partnerName;
    }

    public String getTrainingName() { return trainingName; }
    public Date getTrainingDate() { return trainingDate; }
    public String getTrainingType() { return trainingType; }
    public Integer getTrainingDuration() { return trainingDuration; }
    public String getPartnerName() { return partnerName; }
}