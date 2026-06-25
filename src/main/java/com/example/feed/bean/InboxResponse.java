package com.example.feed.bean;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InboxResponse {

    private Long id;

    private String title;

    private String message;

    private boolean read;

    private LocalDateTime createdAt;
}