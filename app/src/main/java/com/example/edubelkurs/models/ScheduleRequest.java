package com.example.edubelkurs.models;

public class ScheduleRequest {
    private String courseId;
    private String teacherId;
    private String lessonTitle;
    private String startTime;
    private String endTime;
    private String roomNumber;

    public ScheduleRequest(String courseId, String teacherId, String lessonTitle, String startTime, String endTime, String roomNumber) {
        this.courseId = courseId;
        this.teacherId = teacherId;
        this.lessonTitle = lessonTitle;
        this.startTime = startTime;
        this.endTime = endTime;
        this.roomNumber = roomNumber;
    }
}