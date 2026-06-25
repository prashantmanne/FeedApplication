package com.example.feed.serviceImpl;

import com.example.feed.bean.CommentRequest;
import com.example.feed.bean.CommentResponse;
import com.example.feed.bean.UserSummaryResponse;
import com.example.feed.entity.Comment;
import com.example.feed.entity.Post;
import com.example.feed.entity.User;
import com.example.feed.entity.PostStatus;
import com.example.feed.repositary.CommentRepository;
import com.example.feed.repositary.PostRepository;
import com.example.feed.repositary.UserRepository;
import com.example.feed.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;

    @Override
    public CommentResponse addComment(Long postId, CommentRequest request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        if (post.getStatus() != PostStatus.APPROVED) {
            throw new RuntimeException("Cannot comment on a post that is not approved");
        }

        Comment comment = Comment.builder()
                .content(request.getContent())
                .user(user)
                .post(post)
                .build();

        Comment saved = commentRepository.save(comment);
        return toResponse(saved);
    }

    @Override
    public List<CommentResponse> getCommentsByPost(Long postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));
        return commentRepository.findByPostOrderByCreatedAtAsc(post)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteComment(Long commentId, String username) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));
        if (!comment.getUser().getUsername().equals(username)) {
            throw new RuntimeException("You are not allowed to delete this comment");
        }
        commentRepository.delete(comment);
    }

    private CommentResponse toResponse(Comment comment) {
        return CommentResponse.builder()
                .id(comment.getId())
                .content(comment.getContent())
                .createdAt(comment.getCreatedAt())
                .user(UserSummaryResponse.builder()
                        .id(comment.getUser().getId())
                        .name(comment.getUser().getName())
                        .username(comment.getUser().getUsername())
                        .build())
                .build();
    }
}