package com.scheduler.task_scheduler.dto;

import com.scheduler.task_scheduler.entity.PersonalTaskStatus;

import java.time.LocalDateTime;

public record PersonalTaskResponse(
        Long id,
        String taskName,
        LocalDateTime startTime,
        LocalDateTime endTime,
        LocalDateTime actualCompletedAt,
        PersonalTaskStatus status,
        Long agentId,
        String agentName
) {
}