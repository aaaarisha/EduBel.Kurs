package com.example.edubelkurs.models;

public class InviteCodeHistoryResponse {
    private String code;
    private String status;
    private String senderName;
    private String receiverName;
    private String createdAt;

    // Геттеры для Адаптера
    public String getCode() { return code; }
    public String getStatus() { return status; }
    public String getSenderName() { return senderName; }
    public String getReceiverName() { return receiverName; }
    public String getCreatedAt() { return createdAt; }
}