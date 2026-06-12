package com.scheduler.task_scheduler.mapper;

import com.scheduler.task_scheduler.dto.*;
import com.scheduler.task_scheduler.entity.*;

public final class EntityDtoMapper {

    private EntityDtoMapper() {
    }

    public static PersonalTaskResponse toPersonalTaskResponse(PersonalTask task) {
        return new PersonalTaskResponse(
                task.getId(),
                task.getTaskName(),
                task.getStartTime(),
                task.getEndTime(),
                task.getActualCompletedAt(),
                task.getStatus(),
                task.getAgent() != null ? task.getAgent().getId() : null,
                task.getAgent() != null ? task.getAgent().getAgentName() : null
        );
    }

    public static GlobalTaskResponse toGlobalTaskResponse(GlobalTask task) {
        return new GlobalTaskResponse(
                task.getId(),
                task.getTaskName(),
                task.getDurationMinutes(),
                task.getStatus()
        );
    }

    public static TaskAssignmentResponse toTaskAssignmentResponse(TaskAssignment assignment) {
        return new TaskAssignmentResponse(
                assignment.getId(),
                assignment.getAgent() != null ? assignment.getAgent().getId() : null,
                assignment.getAgent() != null ? assignment.getAgent().getAgentName() : null,
                assignment.getGlobalTask() != null ? assignment.getGlobalTask().getId() : null,
                assignment.getGlobalTask() != null ? assignment.getGlobalTask().getTaskName() : null,
                assignment.getGlobalTask() != null ? assignment.getGlobalTask().getDurationMinutes() : null,
                assignment.getAssignedAt(),
                assignment.getCompletedAt()
        );
    }

    public static NotificationResponse toNotificationResponse(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getMessage(),
                notification.getCreatedAt(),
                notification.getStatus(),
                notification.getAgent() != null ? notification.getAgent().getId() : null,
                notification.getAgent() != null ? notification.getAgent().getAgentName() : null
        );
    }
}