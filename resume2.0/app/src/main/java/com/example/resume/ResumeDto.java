package com.example.resume;

public class ResumeDto {
    private int id;
    private String resume;

    public int getId() {
        return id;
    }

    public String getResume() {
        return resume != null ? resume : "";
    }
}
