package com.example.feed.controller;

import com.example.feed.service.LikeService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/likes")
@RequiredArgsConstructor
public class LikeController {

    private final LikeService likeService;

    @PostMapping("/{postId}")
    public ResponseEntity<Integer>
    toggleLike(

            @PathVariable Long postId,

            Authentication authentication) {

        String username = authentication.getName();

        int likeCount =
                likeService.toggleLike(
                        postId,
                        username);

        return ResponseEntity.ok(likeCount);
    }
}