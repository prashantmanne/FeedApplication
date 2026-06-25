package com.example.feed.service;

import com.example.feed.bean.AdminMessageRequest;
import com.example.feed.bean.AdminPostActionRequest;
import com.example.feed.bean.DashboardStatsResponse;
import com.example.feed.bean.PostResponse;
import com.example.feed.entity.PostStatus;

import org.springframework.data.domain.Page;

public interface AdminService {
    Page<PostResponse> getPendingPosts(int page, int size);
    PostResponse reviewPost(Long postId, AdminPostActionRequest request);
//    Page<PostResponse> getAllPostsByStatus(PostStatus status, int page, int size);
    String sendMessage(
            AdminMessageRequest request);

    DashboardStatsResponse getDashboardStats();
	Page<PostResponse> getAllPostsByStatus(PostStatus status, int page, int size);
}