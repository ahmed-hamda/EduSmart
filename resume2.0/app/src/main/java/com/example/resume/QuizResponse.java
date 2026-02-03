package com.example.resume;

import java.util.List;

public class QuizResponse {
    private int quiz_id;
    private Quiz quiz;

    public int getQuizId() { return quiz_id; }
    public Quiz getQuiz() { return quiz; }

    public static class Quiz {
        private String title;
        private List<Question> questions;

        public String getTitle() { return title; }
        public List<Question> getQuestions() { return questions; }
    }
}
