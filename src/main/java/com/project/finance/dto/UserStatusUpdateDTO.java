package com.project.finance.dto;



import jakarta.validation.constraints.NotNull;

public class UserStatusUpdateDTO {

    @NotNull(message = "Status (isActive) is required")
    private Boolean isActive;

    public UserStatusUpdateDTO() {
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
}