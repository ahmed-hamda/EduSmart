package com.example.resume;

public class ShareItem {

    private String title;
    private String fromName;
    private String date;
    private String type;       // "Résumé", "Quiz", "Chapitre"
    private String courseName;

    public ShareItem(String title, String fromName, String date, String type, String courseName) {
        this.title = title;
        this.fromName = fromName;
        this.date = date;
        this.type = type;
        this.courseName = courseName;
    }

    public String getTitle() {
        return title;
    }

    public String getFromName() {
        return fromName;
    }

    public String getDate() {
        return date;
    }

    public String getType() {
        return type;
    }

    public String getCourseName() {
        return courseName;
    }
}
