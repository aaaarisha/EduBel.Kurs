package com.example.edubelkurs.models;

public class SectionResponse {
    private String id;
    private String title;
    private String type; // "video", "text", "test"
    private int orderIndex;
    private SectionMaterialResponse material;
    private String testId; // <--- ДОБАВЛЕНО
    private boolean isCompleted;
    private boolean isUnlocked;

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getType() { return type; }
    public int getOrderIndex() { return orderIndex; }
    public SectionMaterialResponse getMaterial() { return material; }
    public String getTestId() { return testId; } // <--- ГЕТТЕР
    public boolean isCompleted() { return isCompleted; }
    public boolean isUnlocked() { return isUnlocked; }
}