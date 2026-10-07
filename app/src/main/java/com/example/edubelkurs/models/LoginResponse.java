package com.example.edubelkurs.models;

public class LoginResponse {
    private String token;
    private String role;
    private String requestStatus; // Наше новое поле!

    public String getToken() {
        return token;
    }

    public String getRole() {
        return role;
    }

    public String getRequestStatus() {
        return requestStatus;
    }


}