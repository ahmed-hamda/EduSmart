package com.example.resume;

public class LoginResponse {

    private String access_token;
    private String token; // au cas où ton backend renvoie les deux
    private UserDto user;

    public String getAccessToken() {
        if (access_token != null) return access_token;
        return token;
    }

    public UserDto getUser() {
        return user;
    }
}
