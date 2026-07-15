package com.gym.crm.dto;

public class TrainingTypeResponse {
    private String trainingType;
    private Long trainingTypeId;

    public TrainingTypeResponse(String trainingType, Long trainingTypeId) {
        this.trainingType = trainingType;
        this.trainingTypeId = trainingTypeId;
    }

    public String getTrainingType() { return trainingType; }
    public Long getTrainingTypeId() { return trainingTypeId; }
}