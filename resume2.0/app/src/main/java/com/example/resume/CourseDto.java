package com.example.resume;

public class CourseDto {

    private int id;
    private String titre;
    private Integer category_id;

    // optionnel si ton API renvoie le nom :
    private String category_name;
    private String image_url;

    public int getId() {
        return id;
    }

    public String getTitre() {
        return titre;
    }

    public Integer getCategoryId() {
        return category_id;
    }

    public String getCategoryName() {
        return category_name;
    }

    public String getImageUrl() {
        return image_url;
    }

    // 🔹 Setter qu'on ajoute pour pouvoir injecter le nom depuis l'adapter
    public void setCategoryName(String categoryName) {
        this.category_name = categoryName;
    }
}
