package com.example.edubelkurs.models;

import java.util.List;

public class CreateTestRequest {
    private String title;
    private int passingScore;
    private List<CreateQuestionRequest> questions;

    public CreateTestRequest(String title, int passingScore, List<CreateQuestionRequest> questions) {
        this.title = title;
        this.passingScore = passingScore;
        this.questions = questions;
    }

    public static class CreateQuestionRequest {
        private String type;
        private String questionText;
        private String referenceAnswer;
        private int orderIndex;
        private List<CreateOptionRequest> options;

        public CreateQuestionRequest(String type, String questionText, String referenceAnswer, int orderIndex, List<CreateOptionRequest> options) {
            this.type = type;
            this.questionText = questionText;
            this.referenceAnswer = referenceAnswer;
            this.orderIndex = orderIndex;
            this.options = options;
        }
    }

    public static class CreateOptionRequest {
        private String text;
        private boolean isCorrect;
        private int orderIndex;

        public CreateOptionRequest(String text, boolean isCorrect, int orderIndex) {
            this.text = text;
            this.isCorrect = isCorrect;
            this.orderIndex = orderIndex;
        }
    }
}