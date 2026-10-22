package com.example.edubelkurs.models;

import java.io.Serializable;

public class UserModel implements Serializable {
    private String id;
    private String firstName;
    private String lastName;
    private String patronymic;
    private String email;
    private String phone;
    private String region;
    private String city;
    private String position;
    private String role;
    @com.google.gson.annotations.SerializedName("uiMode")
    private String uiMode;
    private String organizationId;

    // Геттеры
    public String getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getPatronymic() { return patronymic; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getRegion() { return region; }
    public String getCity() { return city; }
    public String getPosition() { return position; }
    public String getRole() { return role; }
    public String getUiMode() { return uiMode; }
    public String getOrganizationId() { return organizationId; }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setEmail(String email) {
        this.email = email;
    }
    public void setRole(String  role){this.role = role;}

    public void setUiMode(String uiMode) { this.uiMode = uiMode; }

    // Метод для получения полного ФИО
    public String getFullName() {
        return lastName + " " + firstName + (patronymic != null ? " " + patronymic : "");
    }
}