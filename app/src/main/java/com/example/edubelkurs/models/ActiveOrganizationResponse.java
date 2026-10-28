package com.example.edubelkurs.models;

public class ActiveOrganizationResponse {
    private String id;
    private String name;

    public String getId() { return id; }
    public String getName() { return name; }

    // Переопределяем toString, чтобы AutoCompleteTextView сам показывал имена
    @Override
    public String toString() {
        return name;
    }
}