package com.aistudycompanion.models;

import java.util.List;

public class QuizResponse {
    private String title;
    private List<Quiz.Question> questions;

    public String getTitle() { return title; }
    public List<Quiz.Question> getQuestions() { return questions; }
}
