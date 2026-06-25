package com.example.feed.controller;

import com.example.feed.bean.*;
import com.example.feed.entity.PostStatus;
import com.example.feed.service.AdminService;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/pending-posts")
    public ResponseEntity<Page<PostResponse>>
    getPendingPosts(

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size) {

        return ResponseEntity.ok(
                adminService.getPendingPosts(
                        page,
                        size));
    }

    @PutMapping("/review/{postId}")
    public ResponseEntity<PostResponse>
    reviewPost(

            @PathVariable Long postId,

            @RequestBody
            AdminPostActionRequest request) {

        return ResponseEntity.ok(
                adminService.reviewPost(
                        postId,
                        request));
    }

    @GetMapping("/posts")
    public ResponseEntity<Page<PostResponse>>
    getPostsByStatus(

            @RequestParam(defaultValue = "APPROVED")
            PostStatus status,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size) {

        return ResponseEntity.ok(
                adminService.getAllPostsByStatus(
                        status,
                        page,
                        size));
    }
    @PostMapping("/messages")
    public ResponseEntity<String>
    sendMessage(

            @RequestBody
            AdminMessageRequest request) {

        return ResponseEntity.ok(
                adminService.sendMessage(
                        request));
    }

    @GetMapping("/stats")
    public ResponseEntity<DashboardStatsResponse>
    getStats() {

        return ResponseEntity.ok(
                adminService.getDashboardStats());
    }
}