package com.scheduler.task_scheduler.dto;

import com.scheduler.task_scheduler.entity.NotificationStatus;

import java.time.LocalDateTime;

public record NotificationResponse(
        Long id,
        String message,
        LocalDateTime createdAt,
        NotificationStatus status,
        Long agentId,
        String agentName
) {
}