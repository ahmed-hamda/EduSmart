package com.example.resume;

import java.util.List;

public class Question {
    private String id;
    private String text;
    private String type; // "mcq" ou "boolean"
    private List<String> options; // peut être null si boolean
    private List<Integer> answer; // indices corrects
    private String explanation;

    public String getId() { return id; }
    public String getText() { return text; }
    public String getType() { return type; }
    public List<String> getOptions() { return options; }
    public List<Integer> getAnswer() { return answer; }
    public String getExplanation() { return explanation; }
}
