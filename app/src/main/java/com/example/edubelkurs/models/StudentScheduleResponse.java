package com.example.edubelkurs.models;

public class StudentScheduleResponse {
    private String id;
    private String lessonTitle;
    private String courseTitle;
    private String startTime;
    private String endTime;
    private String teacherName;
    private String roomNumber;

    public String getId() { return id; }
    public String getLessonTitle() { return lessonTitle; }
    public String getCourseTitle() { return courseTitle; }
    public String getStartTime() { return startTime; }
    public String getEndTime() { return endTime; }
    public String getTeacherName() { return teacherName; }
    public String getRoomNumber() { return roomNumber; }
}