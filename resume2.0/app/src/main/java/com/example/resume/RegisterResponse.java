package com.example.resume;

public class RegisterResponse {

    private String msg;
    private String access_token;
    private UserDto user;

    public String getMsg() {
        return msg;
    }

    public String getAccessToken() {
        return access_token;
    }

    public UserDto getUser() {
        return user;
    }
}
