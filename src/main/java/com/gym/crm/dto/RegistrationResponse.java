package com.gym.crm.dto;

public class RegistrationResponse {
    private String username;
    private String password;

    public RegistrationResponse(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
}