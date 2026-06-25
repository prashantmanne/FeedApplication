package com.example.feed.bean;

import com.example.feed.entity.PostStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class PostResponse {
    private Long id;
    private String caption;
    private String imageUrl;
    private PostStatus status;
    private String adminNote;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private UserSummaryResponse author;
    private int likeCount;
    private boolean likedByCurrentUser;
    private List<CommentResponse> comments;
}