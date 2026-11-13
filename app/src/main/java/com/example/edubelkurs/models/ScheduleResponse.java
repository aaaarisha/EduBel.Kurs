package com.example.edubelkurs.models;

public class ScheduleResponse {
    private String id;
    private String courseId;
    private String courseTitle;
    private String teacherId;
    private String teacherName;
    private String lessonTitle;
    private String startTime;
    private String endTime;
    private String roomNumber;

    public String getId() { return id; }
    public String getCourseTitle() { return courseTitle; }
    public String getTeacherName() { return teacherName; }
    public String getLessonTitle() { return lessonTitle; }
    public String getStartTime() { return startTime; }
    public String getEndTime() { return endTime; }
    public String getRoomNumber() { return roomNumber; }
    public  String getTeacherId(){return teacherId;}
    public  String getCourseId(){return courseId;}
}