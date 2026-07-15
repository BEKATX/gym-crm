package com.gym.crm.dto;

import jakarta.validation.constraints.NotNull;

public class StatusRequest {
    @NotNull(message = "isActive is required")
    private Boolean isActive;

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean active) { this.isActive = active; }
}