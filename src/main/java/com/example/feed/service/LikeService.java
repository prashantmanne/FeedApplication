package com.example.feed.service;

public interface LikeService {
    int toggleLike(Long postId, String username); // returns updated like count
}