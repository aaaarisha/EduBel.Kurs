package com.example.edubelkurs.models;

public class RoleRequestPayload {
    private String userId;
    private String requestedRole;
    private String organizationId;

    public RoleRequestPayload(String userId, String requestedRole, String organizationId) {
        this.userId = userId;
        this.requestedRole = requestedRole;
        this.organizationId = organizationId;
    }
}