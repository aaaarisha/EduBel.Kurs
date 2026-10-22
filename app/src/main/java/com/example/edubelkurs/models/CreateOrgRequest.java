package com.example.edubelkurs.models;

public class CreateOrgRequest {
    private String name;
    private String type;
    private String cityName;
    private String address;
    private String localAdminEmail;

    public CreateOrgRequest(String name, String type, String cityName, String address, String localAdminEmail) {
        this.name = name;
        this.type = type;
        this.cityName = cityName;
        this.address = address;
        this.localAdminEmail = localAdminEmail;
    }
}