package com.example.feed.service;

import com.example.feed.bean.CommentResponse;
import com.example.feed.bean.CommentRequest;

import java.util.List;

public interface CommentService {
    CommentResponse addComment(Long postId, CommentRequest request, String username);
    List<CommentResponse> getCommentsByPost(Long postId);
    void deleteComment(Long commentId, String username);
}