package com.example.resume;

public class CategoryDto {
    private int id;
    private String name;
    private String description;
    private String image_url; // si tu l'utilises côté backend

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getImageUrl() {
        return image_url;
    }
}
