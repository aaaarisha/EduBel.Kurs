package com.example.edubelkurs.models;

public class CourseCatalogResponse {
    private String id;
    private String title;
    private String complexity;
    private String startDate;
    private String endDate;
    private String teacherName;
    private String organizationName;
    private int studentsCount;
    private boolean isEnrolled;
    private boolean isFavorite;
    private String coverUrl;

    public boolean isEnrolled() {
        return isEnrolled;
    }
    public boolean isFavorite() { return isFavorite; }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getComplexity() { return complexity; }
    public String getStartDate() { return startDate; }
    public String getEndDate() { return endDate; }
    public String getTeacherName() { return teacherName; }
    public String getOrganizationName() { return organizationName; }
    public int getStudentsCount() { return studentsCount; }

    public void setEnrolled(boolean enrolled) {
        isEnrolled = enrolled;
    }
    public void setFavorite(boolean favorite) { isFavorite = favorite; }
    public String getCoverUrl() { return coverUrl; }
}