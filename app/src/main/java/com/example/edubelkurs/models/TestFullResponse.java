package com.example.edubelkurs.models;
import java.util.List;

public class TestFullResponse {
    private String id;
    private String title;
    private int passingScore;

    private Integer timeLimitMinutes;
    private boolean shuffleQuestions;
    private boolean shuffleOptions;
    private boolean showCorrectAnswers;
    private Integer previousScore;
    private List<QuestionFullResponse> questions;

    public String getId() { return id; }
    public String getTitle() { return title; }
    public int getPassingScore() { return passingScore; }
    public Integer getTimeLimitMinutes() { return timeLimitMinutes; }
    public boolean isShuffleQuestions() { return shuffleQuestions; }
    public boolean isShuffleOptions() { return shuffleOptions; }
    public Integer getPreviousScore() { return previousScore; }
    public boolean isShowCorrectAnswers() { return showCorrectAnswers; }
    public List<QuestionFullResponse> getQuestions() { return questions; }

    public static class QuestionFullResponse {
        private String id;
        private String type;
        private String questionText;
        private String referenceAnswer;
        private int orderIndex;
        private List<OptionFullResponse> options;

        public String getId() { return id; }
        public String getType() { return type; }
        public String getQuestionText() { return questionText; }
        public String getReferenceAnswer() { return referenceAnswer; }
        public int getOrderIndex() { return orderIndex; }

        public List<OptionFullResponse> getOptions() { return options; }
    }

    public static class OptionFullResponse {
        private String id;
        private String text;
        private boolean isCorrect;
        private int orderIndex;

        public String getId() { return id; }
        public String getText() { return text; }
        public boolean isCorrect() { return isCorrect; }
        public int getOrderIndex() { return orderIndex; }
    }
}