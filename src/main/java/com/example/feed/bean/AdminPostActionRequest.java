package com.example.feed.bean;

import com.example.feed.entity.PostStatus;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AdminPostActionRequest {

    @NotNull(message = "Status is required")
    private PostStatus status; // APPROVED or REJECTED

    private String adminNote; // optional rejection reason
}