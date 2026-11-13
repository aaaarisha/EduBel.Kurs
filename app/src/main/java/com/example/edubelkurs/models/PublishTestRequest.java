package com.example.edubelkurs.models;

public class PublishTestRequest {
    private String moduleId;
    private int timeLimitMinutes;
    private int maxAttempts;
    private boolean showCorrectAnswers;
    private boolean showScore;
    private boolean shuffleQuestions;
    private boolean shuffleOptions;
    private boolean isFinalExam;

    public PublishTestRequest(String moduleId, int timeLimitMinutes, int maxAttempts, boolean showCorrectAnswers, boolean showScore, boolean shuffleQuestions, boolean shuffleOptions, boolean isFinalExam) {
        this.moduleId = moduleId;
        this.timeLimitMinutes = timeLimitMinutes;
        this.maxAttempts = maxAttempts;
        this.showCorrectAnswers = showCorrectAnswers;
        this.showScore = showScore;
        this.shuffleQuestions = shuffleQuestions;
        this.shuffleOptions = shuffleOptions;
        this.isFinalExam = isFinalExam;
    }



}