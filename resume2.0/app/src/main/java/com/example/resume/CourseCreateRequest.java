package com.example.resume;

public class CourseCreateRequest {

    private String titre;
    private Integer category_id;
    private String image_url;

    public CourseCreateRequest(String titre, Integer categoryId, String imageUrl) {
        this.titre = titre;
        this.category_id = categoryId;
        this.image_url = imageUrl;
    }
}
