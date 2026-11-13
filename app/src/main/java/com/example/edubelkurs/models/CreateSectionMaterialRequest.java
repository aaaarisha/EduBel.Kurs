package com.example.edubelkurs.models;

public class CreateSectionMaterialRequest {
    private String moduleId;
    private String title;
    private String type; // "video" или "text"
    private int orderIndex;
    private String videoUrl;
    private String contentText;
    private String attachmentUrl;

    public CreateSectionMaterialRequest(String moduleId, String title, String type, int orderIndex, String videoUrl, String contentText, String attachmentUrl) {
        this.moduleId = moduleId;
        this.title = title;
        this.type = type;
        this.orderIndex = orderIndex;
        this.videoUrl = videoUrl;
        this.contentText = contentText;
        this.attachmentUrl = attachmentUrl;
    }
}