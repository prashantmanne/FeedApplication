package com.example.feed.serviceImpl;

import com.example.feed.bean.AdminMessageRequest;
import com.example.feed.bean.AdminPostActionRequest;
import com.example.feed.bean.CommentResponse;
import com.example.feed.bean.DashboardStatsResponse;
import com.example.feed.bean.PostResponse;
import com.example.feed.bean.UserSummaryResponse;
import com.example.feed.entity.AdminMessage;
import com.example.feed.entity.InboxEntity;
import com.example.feed.entity.Post;
import com.example.feed.entity.PostStatus;
import com.example.feed.entity.User;
import com.example.feed.repositary.AdminMessageRepository;
import com.example.feed.repositary.CommentRepository;
import com.example.feed.repositary.InboxRepository;
import com.example.feed.repositary.LikeRepository;
import com.example.feed.repositary.PostRepository;
import com.example.feed.repositary.UserRepository;
import com.example.feed.service.AdminService;
import lombok.RequiredArgsConstructor;

import org.springframework.boot.webmvc.autoconfigure.WebMvcProperties.Apiversion.Use;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final PostRepository postRepository;
    private final LikeRepository likeRepository;
    private final UserRepository userRepository;
    private final CommentRepository commentRepository;
    private final AdminMessageRepository
    adminMessageRepository;
    private final InboxRepository inboxRepository;

    @Override
    public Page<PostResponse> getPendingPosts(int page, int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by("createdAt").ascending());
        return postRepository.findByStatusOrderByCreatedAtAsc(PostStatus.PENDING, pageable)
                .map(this::toPostResponse);
    }

    @Override
    public PostResponse reviewPost(Long postId, AdminPostActionRequest request) {
        if (request.getStatus() == PostStatus.PENDING) {
            throw new RuntimeException("Invalid action: status must be APPROVED or REJECTED");
        }

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found: " + postId));

        if (post.getStatus() != PostStatus.PENDING) {
            throw new RuntimeException("Post has already been reviewed");
        }
        
        post.setStatus(request.getStatus());
        post.setAdminNote(request.getAdminNote());
        Post updated = postRepository.save(post);
        return toPostResponse(updated);
    }

  @Override
public Page<PostResponse>
getAllPostsByStatus(

        PostStatus status,
        int page,
        int size) {

    PageRequest pageable =
            PageRequest.of(
                    page,
                    size,
                    Sort.by("createdAt")
                            .descending());

    return postRepository
            .findByStatusOrderByCreatedAtDesc(
                    status,
                    pageable)
            .map(this::toPostResponse);
}

  @Override
  public String sendMessage(
          AdminMessageRequest request) {

      User user = userRepository
              .findById(request.getUserId())
              .orElseThrow(() ->
                      new RuntimeException(
                              "User not found"));

      // SAVE ADMIN MESSAGE

      AdminMessage adminMessage =
              AdminMessage.builder()
                      .title(request.getTitle())
                      .message(request.getMessage())
                      .type(request.getType())
                      .createdAt(
                              LocalDateTime.now())
                      .user(user)
                      .build();

      adminMessageRepository.save(adminMessage);

      // SAVE TO USER INBOX

      InboxEntity inbox =
              InboxEntity.builder()
                      .title(request.getTitle())
                      .message(request.getMessage())
                      .readStatus(false)
                      .createdAt(
                              LocalDateTime.now())
                      .user(user)
                      .build();

      inboxRepository.save(inbox);

      return "Message Sent Successfully";
  }
    @Override
    public DashboardStatsResponse
    getDashboardStats() {

        return DashboardStatsResponse
                .builder()
                .totalUsers(
                        userRepository.count())
                .totalPosts(
                        postRepository.count())
                .pendingPosts(
                        postRepository.countByStatus(
                                PostStatus.PENDING))
                .approvedPosts(
                        postRepository.countByStatus(
                                PostStatus.APPROVED))
                .rejectedPosts(
                        postRepository.countByStatus(
                                PostStatus.REJECTED))
                .build();
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private PostResponse toPostResponse(Post post) {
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
                .likedByCurrentUser(false)  // admin context — not relevant
                .comments(comments)
                .build();
    }
}