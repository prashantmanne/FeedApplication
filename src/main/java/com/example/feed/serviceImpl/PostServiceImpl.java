package com.example.feed.serviceImpl;

import com.example.feed.bean.CommentResponse;
import com.example.feed.bean.PostResponse;
import com.example.feed.bean.UserSummaryResponse;
import com.example.feed.entity.Post;
import com.example.feed.entity.User;
import com.example.feed.entity.PostStatus;
import com.example.feed.repositary.CommentRepository;
import com.example.feed.repositary.LikeRepository;
import com.example.feed.repositary.PostRepository;
import com.example.feed.repositary.UserRepository;
import com.example.feed.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final LikeRepository likeRepository;
    private final CommentRepository commentRepository;

    @Value("${app.upload.dir:uploads/posts}")
    private String uploadDir;

    @Override
    public PostResponse createPost(String caption, MultipartFile image, String username) {
        User author = getUser(username);

        String imageUrl = null;
        if (image != null && !image.isEmpty()) {
            imageUrl = saveImage(image);
        }

        Post post = Post.builder()
                .caption(caption)
                .imageUrl(imageUrl)
                .author(author)
                .status(PostStatus.PENDING)
                .build();
        // status and createdAt set by @PrePersist

        Post saved = postRepository.save(post);
        return toPostResponse(saved, username);
    }

    @Override
    public Page<PostResponse> getAllApprovedPosts(int page, int size, String currentUsername) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return postRepository.findByStatusOrderByCreatedAtDesc(PostStatus.APPROVED, pageable)
                .map(post -> toPostResponse(post, currentUsername));
    }

    @Override
    public List<PostResponse> getMyPosts(String username) {
        User user = getUser(username);
        return postRepository.findByAuthorOrderByCreatedAtDesc(user)
                .stream()
                .map(post -> toPostResponse(post, username))
                .collect(Collectors.toList());
    }

    @Override
    public List<PostResponse> getUserApprovedPosts(Long userId, String currentUsername) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return postRepository.findByAuthorAndStatusOrderByCreatedAtDesc(user, PostStatus.APPROVED)
                .stream()
                .map(post -> toPostResponse(post, currentUsername))
                .collect(Collectors.toList());
    }

    @Override
    public PostResponse getPostById(Long postId, String currentUsername) {
        Post post = getPost(postId);
        return toPostResponse(post, currentUsername);
    }

    @Override
    public void deletePost(Long postId, String username) {
        Post post = getPost(postId);
        if (!post.getAuthor().getUsername().equals(username)) {
            throw new RuntimeException("You are not allowed to delete this post");
        }
        postRepository.delete(post);
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private PostResponse toPostResponse(Post post, String currentUsername) {
        User currentUser = currentUsername != null
                ? userRepository.findByUsername(currentUsername).orElse(null)
                : null;

        boolean liked = currentUser != null && likeRepository.existsByUserAndPost(currentUser, post);
        int likeCount = likeRepository.countByPost(post);

        List<CommentResponse> comments = commentRepository.findByPostOrderByCreatedAtAsc(post)
                .stream()
                .map(c -> CommentResponse.builder()
                        .id(c.getId())
                        .content(c.getContent())
                        .createdAt(c.getCreatedAt())
                        .user(UserSummaryResponse.builder()
                                .id(c.getUser().getId())
                                .name(c.getUser().getName())
                                .username(c.getUser().getUsername())
                                .build())
                        .build())
                .collect(Collectors.toList());

        return PostResponse.builder()
                .id(post.getId())
                .caption(post.getCaption())
                .imageUrl(post.getImageUrl())
                .status(post.getStatus())
                .adminNote(post.getAdminNote())
                .createdAt(post.getCreatedAt())
                .updatedAt(post.getUpdatedAt())
                .author(UserSummaryResponse.builder()
                        .id(post.getAuthor().getId())
                        .name(post.getAuthor().getName())
                        .username(post.getAuthor().getUsername())
                        .build())
                .likeCount(likeCount)
                .likedByCurrentUser(liked)
                .comments(comments)
                .build();
    }

    private String saveImage(MultipartFile file) {
        try {
            String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
            Path dirPath = Paths.get(uploadDir).toAbsolutePath();
            Files.createDirectories(dirPath);
            Path filePath = dirPath.resolve(filename);
            file.transferTo(filePath.toFile());
            return "/uploads/posts/" + filename;
        } catch (IOException e) {
            throw new RuntimeException("Failed to save image: " + e.getMessage());
        }
    }

    private User getUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
    }

    private Post getPost(Long postId) {
        return postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found: " + postId));
    }
}