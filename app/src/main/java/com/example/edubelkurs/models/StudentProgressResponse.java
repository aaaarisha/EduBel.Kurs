package com.example.edubelkurs.models;

import com.google.gson.annotations.SerializedName;

public class StudentProgressResponse {

    @SerializedName("totalCourses")
    private int total;

    @SerializedName("completedCourses")
    private int completed;

    @SerializedName("overallProgressPercent")
    private int avg;

    public int getTotal() { return total; }
    public int getCompleted() { return completed; }
    public int getAvg() { return avg; }
}