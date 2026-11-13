package com.example.edubelkurs.models;

import java.util.List;

public class ModuleResponse {
    private String id;
    private String title;
    private int orderIndex;
    private List<SectionResponse> sections;

    public String getId() { return id; }
    public String getTitle() { return title; }
    public int getOrderIndex() { return orderIndex; }
    public List<SectionResponse> getSections() { return sections; }
}