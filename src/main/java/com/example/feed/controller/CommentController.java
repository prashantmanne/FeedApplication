package com.example.feed.controller;

import com.example.feed.bean.CommentRequest;
import com.example.feed.bean.CommentResponse;
import com.example.feed.service.CommentService;

import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @PostMapping("/{postId}")
    public ResponseEntity<CommentResponse>
    addComment(

            @PathVariable Long postId,

            @RequestBody CommentRequest request,

            Authentication authentication) {

        String username = authentication.getName();

        return ResponseEntity.ok(
                commentService.addComment(
                        postId,
                        request,
                        username));
    }
    @GetMapping("/post/{postId}")
    public ResponseEntity<List<CommentResponse>>
    getCommentsByPost(

            @PathVariable Long postId) {

        return ResponseEntity.ok(
                commentService.getCommentsByPost(
                        postId
                )
        );
    }
    
    
    @DeleteMapping("/{commentId}")
    public ResponseEntity<?> deleteComment(

            @PathVariable Long commentId,

            Authentication authentication) {

        String username =
                authentication.getName();

        commentService.deleteComment(
                commentId,
                username
        );

        return ResponseEntity.ok(
                "Comment deleted successfully"
        );
    }
}