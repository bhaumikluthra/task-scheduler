package com.scheduler.task_scheduler.dto;

public record CompleteTaskResponse(
        boolean assignmentCreated,
        String message,
        TaskAssignmentResponse assignment
) {
    public static CompleteTaskResponse withAssignment(TaskAssignmentResponse assignment) {
        return new CompleteTaskResponse(true, "Global task assigned during gap.", assignment);
    }

    public static CompleteTaskResponse withoutAssignment(String reason) {
        return new CompleteTaskResponse(false, reason, null);
    }
}