package com.example.edubelkurs.models;

public class LoginResponse {
    private String token;
    private String userId;
    private String role;
    private String requestStatus; // Наше новое поле!
    private String uiMode;
    private  String organizationId;
    private  String organizationName;
    private String name;    // Добавить!
    private String surname;

    public String getToken() {
        return token;
    }

    public String getUserId() { return userId; }

    public String getRole() {
        return role;
    }

    public String getRequestStatus() {
        return requestStatus;
    }

    public String getOrganizationId(){return organizationId;}

    public  String getOrganizationName(){return  organizationName;}

    public  String  getName(){return name;}
    public  String getSurname(){return  surname;}

    public String getUiMode() {
        return  uiMode;
    }
}