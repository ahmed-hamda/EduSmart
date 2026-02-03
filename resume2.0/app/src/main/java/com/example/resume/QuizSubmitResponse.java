package com.example.resume;

import java.util.List;

public class QuizSubmitResponse {

    private double score;
    private int total;
    private int correct;
    private List<Detail> details;

    public double getScore() { return score; }
    public int getTotal() { return total; }
    public int getCorrect() { return correct; }
    public List<Detail> getDetails() { return details; }

    public static class Detail {
        private String id;
        private boolean ok;
        private List<Integer> expected;
        private List<Integer> given;
        private String explanation;

        public String getId() { return id; }
        public boolean isOk() { return ok; }
        public List<Integer> getExpected() { return expected; }
        public List<Integer> getGiven() { return given; }
        public String getExplanation() { return explanation; }
    }
}
