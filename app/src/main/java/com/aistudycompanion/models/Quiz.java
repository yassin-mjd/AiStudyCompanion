package com.aistudycompanion.models;

import java.util.List;

public class Quiz {
    private int id;
    private String title;
    private List<Question> questions;

    public int getId() { return id; }
    public String getTitle() { return title; }
    public List<Question> getQuestions() { return questions; }

    public static class Question {
        private String questionText;
        private List<String> options;
        private int correctOptionIndex;

        public String getQuestionText() { return questionText; }
        public List<String> options() { return options; }
        public int getCorrectOptionIndex() { return correctOptionIndex; }
    }
}
