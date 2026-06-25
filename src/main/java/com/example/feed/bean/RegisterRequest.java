package com.example.feed.bean;

import lombok.Data;

@Data
public class RegisterRequest {

    private String name;

    private String username;

    private String phoneNumber;

    private String password;
}