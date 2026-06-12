package com.scheduler.task_scheduler.dto;

import com.scheduler.task_scheduler.entity.TaskStatus;

public record GlobalTaskResponse(
        Long id,
        String taskName,
        Integer durationMinutes,
        TaskStatus status
) {
}