package com.example.feed.repositary;

import com.example.feed.entity.InboxEntity;
import com.example.feed.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InboxRepository
        extends JpaRepository<InboxEntity, Long> {

    List<InboxEntity> findByUserOrderByCreatedAtDesc(User user);
}