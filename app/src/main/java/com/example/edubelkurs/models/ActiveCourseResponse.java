package com.example.edubelkurs.models;

public class ActiveCourseResponse {
    private String courseId;
    private String title;
    private String complexity;
    private int progressPercent;
    private String coverUrl;

    // --- НОВЫЕ ПОЛЯ ---
    private String startDate;
    private String endDate;
    private String teacherName;
    private String organizationName;
    private int studentsCount;

    // --- СТАРЫЕ ГЕТТЕРЫ ---
    public String getCourseId() { return courseId; }
    public String getTitle() { return title; }
    public String getComplexity() { return complexity; }
    public int getProgressPercent() { return progressPercent; }
    public String getCoverUrl() { return coverUrl; }

    // --- НОВЫЕ ГЕТТЕРЫ ---
    public String getStartDate() { return startDate; }
    public String getEndDate() { return endDate; }
    public String getTeacherName() { return teacherName; }
    public String getOrganizationName() { return organizationName; }
    public int getStudentsCount() { return studentsCount; }
}