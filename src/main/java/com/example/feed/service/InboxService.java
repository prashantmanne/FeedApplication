package com.example.feed.service;

import com.example.feed.bean.InboxResponse;

import java.util.List;

public interface InboxService {

    List<InboxResponse> getInbox();

    void markAllRead();
}