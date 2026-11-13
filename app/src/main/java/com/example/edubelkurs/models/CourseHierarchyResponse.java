package com.example.edubelkurs.models;

import java.util.List;

public class CourseHierarchyResponse {
    private String id;
    private String title;
    private String description;
    private List<ModuleResponse> modules;

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public List<ModuleResponse> getModules() { return modules; }
}