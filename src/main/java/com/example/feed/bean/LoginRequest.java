package com.example.feed.bean;

import lombok.Data;

@Data
public class LoginRequest {

    private String usernameOrPhone;

    private String password;
}