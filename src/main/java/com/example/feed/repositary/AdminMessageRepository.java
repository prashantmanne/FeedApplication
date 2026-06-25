package com.example.feed.repositary;

import com.example.feed.entity.AdminMessage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdminMessageRepository
        extends JpaRepository<AdminMessage, Long> {
}