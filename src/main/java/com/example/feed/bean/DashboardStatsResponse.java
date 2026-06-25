package com.example.feed.bean;

import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DashboardStatsResponse {

    private long totalUsers;

    private long totalPosts;

    private long pendingPosts;

    private long approvedPosts;

    private long rejectedPosts;
}