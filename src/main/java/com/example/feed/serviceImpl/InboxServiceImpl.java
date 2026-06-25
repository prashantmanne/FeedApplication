package com.example.feed.serviceImpl;

import com.example.feed.bean.InboxResponse;

import com.example.feed.entity.InboxEntity;
import com.example.feed.entity.User;

import com.example.feed.repositary.InboxRepository;
import com.example.feed.repositary.UserRepository;

import com.example.feed.service.InboxService;

import lombok.RequiredArgsConstructor;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InboxServiceImpl
        implements InboxService {

    private final InboxRepository inboxRepository;

    private final UserRepository userRepository;

    @Override
    public List<InboxResponse> getInbox() {

        Authentication auth =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        String username =
                auth.getName();

        User user =
                userRepository
                        .findByUsername(username)
                        .orElseThrow(
                                () -> new RuntimeException("User not found")
                        );

        List<InboxEntity> messages =
                inboxRepository
                        .findByUserOrderByCreatedAtDesc(user);

        return messages.stream()
                .map(msg -> InboxResponse.builder()
                        .id(msg.getId())
                        .title(msg.getTitle())
                        .message(msg.getMessage())
                        .read(msg.isReadStatus())
                        .createdAt(msg.getCreatedAt())
                        .build())
                .toList();
    }

    @Override
    public void markAllRead() {

        Authentication auth =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        String username =
                auth.getName();

        User user =
                userRepository
                        .findByUsername(username)
                        .orElseThrow(
                                () -> new RuntimeException("User not found")
                        );

        List<InboxEntity> messages =
                inboxRepository
                        .findByUserOrderByCreatedAtDesc(user);

        messages.forEach(msg ->
                msg.setReadStatus(true)
        );

        inboxRepository.saveAll(messages);
    }
}