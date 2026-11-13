package com.example.edubelkurs.models;
import java.util.ArrayList;
import java.util.List;

public class LocalQuestionModel {
    private String type; // "single_choice", "multiple_choice", "free_text"
    private String text = "";
    private String referenceAnswer = ""; // Для free_text
    private List<LocalOptionModel> options = new ArrayList<>();

    public LocalQuestionModel(String type) {
        this.type = type;
        if (!"free_text".equals(type)) {
            // По умолчанию добавляем 2 пустых варианта ответа
            options.add(new LocalOptionModel());
            options.add(new LocalOptionModel());
        }
    }

    public String getType() { return type; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public String getReferenceAnswer() { return referenceAnswer; }
    public void setReferenceAnswer(String referenceAnswer) { this.referenceAnswer = referenceAnswer; }
    public List<LocalOptionModel> getOptions() { return options; }

    public static class LocalOptionModel {
        public String text = "";
        public boolean isCorrect = false;
    }
}