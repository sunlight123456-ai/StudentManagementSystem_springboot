package com.example.studentmanagement.dto;

import lombok.Data;

@Data
public class AuthResponse {
    private String token;
    private String tokenType = "Bearer";
    private String username;
    private String fullName;
    private String email;

    public AuthResponse(String token, String username, String fullName, String email) {
        this.token = token;
        this.username = username;
        this.fullName = fullName;
        this.email = email;
    }
}
