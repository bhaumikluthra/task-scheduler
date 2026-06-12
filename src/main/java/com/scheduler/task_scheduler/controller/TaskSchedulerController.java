package com.scheduler.task_scheduler.controller;

import com.scheduler.task_scheduler.dto.CompleteTaskResponse;
import com.scheduler.task_scheduler.dto.TaskAssignmentResponse;
import com.scheduler.task_scheduler.service.TaskSchedulerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskSchedulerController {

    private final TaskSchedulerService taskSchedulerService;

    @PostMapping("/personal/{taskId}/complete")
    public ResponseEntity<CompleteTaskResponse> completePersonalTask(@PathVariable Long taskId) {

        Optional<TaskAssignmentResponse> assignmentOpt = taskSchedulerService.completeTask(taskId);

        CompleteTaskResponse response = assignmentOpt
                .map(CompleteTaskResponse::withAssignment)
                .orElseGet(() -> CompleteTaskResponse.withoutAssignment(
                        "No suitable global task could be assigned for the available gap."));

        return ResponseEntity.ok(response);
    }

    @PostMapping("/assignments/{assignmentId}/complete")
    public ResponseEntity<TaskAssignmentResponse> completeAssignment(@PathVariable Long assignmentId) {

        TaskAssignmentResponse response = taskSchedulerService.completeAssignment(assignmentId);

        return ResponseEntity.ok(response);
    }
}