package com.example.badmintongo.network.model;

public class LoginResponse {
    private String accessToken;
    private String token;
    private String tokenType;
    private long expiresIn;
    private UserResponse user;

    public String getAccessToken() {
        return accessToken != null ? accessToken : token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public long getExpiresIn() {
        return expiresIn;
    }

    public UserResponse getUser() {
        return user;
    }
}
