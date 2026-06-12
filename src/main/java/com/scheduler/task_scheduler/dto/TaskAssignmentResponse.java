package com.scheduler.task_scheduler.dto;

import java.time.LocalDateTime;

public record TaskAssignmentResponse(
        Long id,
        Long agentId,
        String agentName,
        Long globalTaskId,
        String globalTaskName,
        Integer durationMinutes,
        LocalDateTime assignedAt,
        LocalDateTime completedAt
) {
}