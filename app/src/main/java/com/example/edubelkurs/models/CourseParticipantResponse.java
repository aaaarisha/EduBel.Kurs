package com.example.edubelkurs.models;

public class CourseParticipantResponse {
    private String userId;
    private String firstName;
    private String lastName;
    private double averageScore;

    public String getUserId() { return userId; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public double getAverageScore() { return averageScore; }
}