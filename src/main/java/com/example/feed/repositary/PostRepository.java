package com.example.feed.repositary;

import com.example.feed.entity.Post;
import com.example.feed.entity.User;
import com.example.feed.entity.PostStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PostRepository extends JpaRepository<Post, Long> {

    // All approved posts (public feed)
    Page<Post> findByStatusOrderByCreatedAtDesc(PostStatus status, Pageable pageable);

    // Posts by a specific user (all statuses — for profile page)
    List<Post> findByAuthorOrderByCreatedAtDesc(User author);

    // Posts by a specific user filtered by status
    List<Post> findByAuthorAndStatusOrderByCreatedAtDesc(User author, PostStatus status);

    // Admin: all posts by status (pending queue)
    Page<Post> findByStatusOrderByCreatedAtAsc(PostStatus status, Pageable pageable);

	long countByStatus(PostStatus pending);
}