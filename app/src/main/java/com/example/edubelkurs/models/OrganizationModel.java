package com.example.edubelkurs.models;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class OrganizationModel implements Serializable {
    private String id;
    private String name;
    private String type; // "private" или "public"
    private String address;
    private String cityName;
    private String status; // "active" или "inactive"
    private String localAdminEmail;
    private int participantsCount;

    // Геттеры
    public String getId() { return id; }
    public String getName() { return name; }
    public String getType() { return type; }
    public String getAddress() { return address; }
    public String getCityName() { return cityName; }
    public String getStatus() { return status; }
    public String getLocalAdminEmail() { return localAdminEmail; }
    public int getParticipantsCount() { return participantsCount; }
}