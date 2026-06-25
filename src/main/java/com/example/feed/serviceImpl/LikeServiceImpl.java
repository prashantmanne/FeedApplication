package com.example.feed.serviceImpl;

import com.example.feed.entity.Like;
import com.example.feed.entity.Post;
import com.example.feed.entity.User;
import com.example.feed.entity.PostStatus;
import com.example.feed.repositary.LikeRepository;
import com.example.feed.repositary.PostRepository;
import com.example.feed.repositary.UserRepository;
import com.example.feed.service.LikeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LikeServiceImpl implements LikeService {

    private final LikeRepository likeRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public int toggleLike(Long postId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        if (post.getStatus() != PostStatus.APPROVED) {
            throw new RuntimeException("Cannot like a post that is not approved");
        }

        Optional<Like> existing = likeRepository.findByUserAndPost(user, post);
        if (existing.isPresent()) {
            likeRepository.delete(existing.get());
        } else {
            likeRepository.save(Like.builder().user(user).post(post).build());
        }

        return likeRepository.countByPost(post);
    }
}