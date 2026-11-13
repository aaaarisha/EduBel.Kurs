package com.example.edubelkurs.models;

public class CourseResponse {
    private String id;
    private String title;
    private String categoryName;
    private String teacherName;
    private int studentsCount;
    private String startDate;
    private String endDate;
    private String coverUrl;
    private String teacherId;

    // Сгенерируй геттеры (Alt+Insert -> Getter)
    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getCategoryName() { return categoryName; }
    public String getTeacherName() { return teacherName; }
    public int getStudentsCount() { return studentsCount; }
    public String getStartDate() { return startDate; }
    public  String getEndDate(){return endDate;}
    public String getCoverUrl() { return coverUrl; }
    public String getTeacherId() {
        return teacherId;
    }


}