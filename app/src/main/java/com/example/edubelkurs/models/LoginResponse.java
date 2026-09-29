package com.example.edubelkurs.models;

public class LoginResponse {
    private String token;
    private String role; // Например: "student", "teacher", "admin"

    public String getToken() { return token; }
    public String getRole() { return role; }
}