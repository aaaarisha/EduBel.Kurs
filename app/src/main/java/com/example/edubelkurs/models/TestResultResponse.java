package com.example.edubelkurs.models;

public class TestResultResponse {
    private String testName;
    private String courseName;
    private String teacherName;
    private int score;
    private boolean isPassed;

    public String getTestName() { return testName; }
    public String getCourseName() { return courseName; }
    public String getTeacherName() { return teacherName; }
    public int getScore() { return score; }
    public boolean isPassed() { return isPassed; }
}