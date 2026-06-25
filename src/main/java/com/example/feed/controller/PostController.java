package com.example.feed.controller;

import com.example.feed.bean.PostResponse;
import com.example.feed.service.PostService;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    // Create Post
    @PostMapping(path = ("/create-post"),consumes = "multipart/form-data")
    public ResponseEntity<PostResponse> createPost(

            @RequestParam("caption") String caption,

            @RequestParam(value = "image",
                    required = false)
            MultipartFile image,

            Authentication authentication) {

        String username = authentication.getName();

        return ResponseEntity.ok(
                postService.createPost(
                        caption,
                        image,
                        username));
    }

    // Get All Approved Posts
    @GetMapping("/all-posts")
    public ResponseEntity<Page<PostResponse>>
    getAllApprovedPosts(

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size,

            Authentication authentication) {

        String username =
                authentication != null
                        ? authentication.getName()
                        : null;

        return ResponseEntity.ok(
                postService.getAllApprovedPosts(
                        page,
                        size,
                        username));
    }

    // Current User Posts
    @GetMapping("/my-posts")
    public ResponseEntity<List<PostResponse>>
    getMyPosts(Authentication authentication) {

        String username = authentication.getName();

        return ResponseEntity.ok(
                postService.getMyPosts(username));
    }

    // Get User Approved Posts
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<PostResponse>>
    getUserApprovedPosts(

            @PathVariable Long userId,

            Authentication authentication) {

        String username =
                authentication != null
                        ? authentication.getName()
                        : null;

        return ResponseEntity.ok(
                postService.getUserApprovedPosts(
                        userId,
                        username));
    }

    // Get Single Post
    @GetMapping("/{postId}")
    public ResponseEntity<PostResponse>
    getPostById(

            @PathVariable Long postId,

            Authentication authentication) {

        String username =
                authentication != null
                        ? authentication.getName()
                        : null;

        return ResponseEntity.ok(
                postService.getPostById(
                        postId,
                        username));
    }

    // Delete Post
    @DeleteMapping("/{postId}")
    public ResponseEntity<String>
    deletePost(

            @PathVariable Long postId,

            Authentication authentication) {

        String username = authentication.getName();

        postService.deletePost(postId, username);

        return ResponseEntity.ok(
                "Post Deleted Successfully");
    }
}