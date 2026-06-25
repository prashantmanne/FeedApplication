package com.example.feed.bean;

import lombok.Data;

@Data
public class AdminMessageRequest {

    private Long userId;

    private String title;

    private String message;

    private String type;
}