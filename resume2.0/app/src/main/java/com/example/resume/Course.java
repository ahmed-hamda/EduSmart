package com.example.resume;

public class Course {

    private int imageResId;
    private String category;
    private String title;

    public Course(int imageResId, String category, String title) {
        this.imageResId = imageResId;
        this.category = category;
        this.title = title;
    }

    public int getImageResId() {
        return imageResId;
    }

    public String getCategory() {
        return category;
    }

    public String getTitle() {
        return title;
    }
}
