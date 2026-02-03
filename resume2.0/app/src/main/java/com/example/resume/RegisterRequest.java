package com.example.resume;

public class RegisterRequest {
    private String nom;
    private String email;
    private String password;
    private String type;

    public RegisterRequest(String nom, String email, String password, String type) {
        this.nom = nom;
        this.email = email;
        this.password = password;
        this.type = type;
    }
}
