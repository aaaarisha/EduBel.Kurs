package com.example.edubelkurs.models;

public class PendingRequestModel {
    private String requestId;
    private String fullName;
    private String email;
    private String position;
    private String organizationName;
    private String requestedRole;

    public String getRequestId() { return requestId; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPosition() { return position; }
    public String getOrganizationName() { return organizationName; }
    public String getRequestedRole() { return requestedRole; }
}