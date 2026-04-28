package com.example;

import java.io.Serializable;

public class LoginRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String userId;
    private final String password;
    private final LoginType type;

    public LoginRequest(String userId, String password, LoginType type) {
        this.userId   = userId;
        this.password = password;
        this.type     = type;
    }

    public String getUserId() { return userId; }
    public String getPassword() { return password; }
    public LoginType getType() { return type; }
}