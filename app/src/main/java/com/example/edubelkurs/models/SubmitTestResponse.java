package com.example.edubelkurs.models;

public class SubmitTestResponse {
    private String message;
    private boolean isPassed;
    private boolean isFinalExam;
    private int score;
    private int passingScore;

    public String getMessage() { return message; }
    public boolean isPassed() { return isPassed; }
    public boolean isFinalExam() { return isFinalExam; }
    public int getScore() { return score; }
    public int getPassingScore() { return passingScore; }
}