package com.example.feed.service;


import com.example.feed.bean.PostResponse;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface PostService {

    // Create post with optional image
    PostResponse createPost(String caption, MultipartFile image, String username);

    // Public feed - all approved posts (paginated)
    Page<PostResponse> getAllApprovedPosts(int page, int size, String currentUsername);

    // Current user's posts (all statuses)
    List<PostResponse> getMyPosts(String username);

    // A specific user's approved posts
    List<PostResponse> getUserApprovedPosts(Long userId, String currentUsername);

    // Single post detail
    PostResponse getPostById(Long postId, String currentUsername);

    // Delete own post
    void deletePost(Long postId, String username);
}