package com.example.edubelkurs.models;

public class CreateCourseRequest {
    private String title;
    private String description;
    private String teacherId;
    private String startDate;
    private String endDate;
    private String complexity; // <-- ИЗМЕНИЛИ НА complexity

    public CreateCourseRequest(String title, String description, String teacherId, String startDate, String endDate, String complexity) {
        this.title = title;
        this.description = description;
        this.teacherId = teacherId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.complexity = complexity;
    }
}