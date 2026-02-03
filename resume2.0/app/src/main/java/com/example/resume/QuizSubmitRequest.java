package com.example.resume;

import java.util.Map;
import java.util.List;

public class QuizSubmitRequest {
    private Map<String, List<Integer>> answers;

    public QuizSubmitRequest(Map<String, List<Integer>> answers) {
        this.answers = answers;
    }

    public Map<String, List<Integer>> getAnswers() {
        return answers;
    }
}
