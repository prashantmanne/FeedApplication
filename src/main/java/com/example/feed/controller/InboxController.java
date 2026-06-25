package com.example.feed.controller;

import com.example.feed.bean.InboxResponse;

import com.example.feed.service.InboxService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inbox")
@RequiredArgsConstructor
public class InboxController {

    private final InboxService inboxService;

    @GetMapping
    public ResponseEntity<?> getInbox() {

        List<InboxResponse> data =
                inboxService.getInbox();

        Map<String, Object> response =
                new HashMap<>();

        response.put("success", true);

        response.put("data", data);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/read-all")
    public ResponseEntity<?> markAllRead() {

        inboxService.markAllRead();

        Map<String, Object> response =
                new HashMap<>();

        response.put("success", true);

        response.put("message", "All messages marked as read");

        return ResponseEntity.ok(response);
    }
}