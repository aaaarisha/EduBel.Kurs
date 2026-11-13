package com.example.edubelkurs.models;

public class CreateModuleRequest {
    private String courseId;
    private String title;
    private int orderIndex;

    public CreateModuleRequest(String courseId, String title, int orderIndex) {
        this.courseId = courseId;
        this.title = title;
        this.orderIndex = orderIndex;
    }
}