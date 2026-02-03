package com.example.resume;

public class UpdateProfileRequest {

    private String nom;
    private String email;
    private String password;  // peut être null ou ""

    public UpdateProfileRequest(String nom, String email, String password) {
        this.nom = nom;
        this.email = email;
        this.password = password;
    }

    public String getNom() { return nom; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
}
