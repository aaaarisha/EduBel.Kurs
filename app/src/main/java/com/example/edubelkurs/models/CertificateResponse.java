package com.example.edubelkurs.models;

public class CertificateResponse {
    private String id;
    private String courseName;
    private String issueDate;
    private int finalScore;

    public String getId() { return id; }
    public String getCourseName() { return courseName; }
    public String getIssueDate() { return issueDate; }
    public int getFinalScore() { return finalScore; }
}