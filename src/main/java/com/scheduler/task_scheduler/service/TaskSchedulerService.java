package com.scheduler.task_scheduler.service;

import com.scheduler.task_scheduler.dto.NotificationResponse;
import com.scheduler.task_scheduler.dto.TaskAssignmentResponse;
import com.scheduler.task_scheduler.entity.*;
import com.scheduler.task_scheduler.exception.InvalidTaskStateException;
import com.scheduler.task_scheduler.exception.ResourceNotFoundException;
import com.scheduler.task_scheduler.mapper.EntityDtoMapper;
import com.scheduler.task_scheduler.repository.GlobalTaskRepository;
import com.scheduler.task_scheduler.repository.NotificationRepository;
import com.scheduler.task_scheduler.repository.PersonalTaskRepository;
import com.scheduler.task_scheduler.repository.TaskAssignmentRepository;
import com.scheduler.task_scheduler.util.GlobalTaskSelector;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TaskSchedulerService {

    private final PersonalTaskRepository personalTaskRepository;
    private final GlobalTaskRepository globalTaskRepository;
    private final TaskAssignmentRepository taskAssignmentRepository;
    private final NotificationRepository notificationRepository;

    @Transactional
    public Optional<TaskAssignmentResponse> completeTask(Long taskId) {

        PersonalTask task = personalTaskRepository.findById(taskId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Personal task not found with id: " + taskId));

        LocalDateTime now = LocalDateTime.now();

        task.setStatus(PersonalTaskStatus.COMPLETED);
        task.setActualCompletedAt(now);

        personalTaskRepository.save(task);

        List<PersonalTask> nextTasks =
                personalTaskRepository.findNextTasks(
                        task.getAgent().getId(),
                        now,
                        PageRequest.of(0, 1)
                );

        if (nextTasks.isEmpty()) {
            return Optional.empty();
        }

        PersonalTask nextTask = nextTasks.get(0);

        long gap = Duration
                .between(now, nextTask.getStartTime())
                .toMinutes();

        if (gap <= 0) {
            return Optional.empty();
        }

        List<GlobalTask> pendingTasksSortedByDuration =
                globalTaskRepository.findByStatusOrderByDurationMinutesAscForUpdate(TaskStatus.PENDING);

        Optional<GlobalTask> globalTaskOpt =
                GlobalTaskSelector.findLargestFittingTask(pendingTasksSortedByDuration, (int) gap);

        if (globalTaskOpt.isEmpty()) {
            return Optional.empty();
        }

        GlobalTask globalTask = globalTaskOpt.get();

        globalTask.setStatus(TaskStatus.ASSIGNED);

        globalTaskRepository.save(globalTask);

        TaskAssignment assignment =
                TaskAssignment.builder()
                        .agent(task.getAgent())
                        .globalTask(globalTask)
                        .assignedAt(now)
                        .build();

        assignment =
                taskAssignmentRepository.save(assignment);

        String agentName = task.getAgent().getAgentName();
        String globalTaskName = globalTask.getTaskName();
        Integer duration = globalTask.getDurationMinutes();

        TaskAssignmentResponse response = new TaskAssignmentResponse(
                assignment.getId(),
                task.getAgent().getId(),
                agentName,
                globalTask.getId(),
                globalTaskName,
                duration,
                assignment.getAssignedAt(),
                assignment.getCompletedAt()
        );

        return Optional.of(response);
    }

    @Transactional
    public TaskAssignmentResponse completeAssignment(Long assignmentId) {
        TaskAssignment assignment = taskAssignmentRepository.findById(assignmentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Task assignment not found with id: " + assignmentId));

        if (assignment.getCompletedAt() != null) {
            throw new InvalidTaskStateException(
                    "Task assignment with id " + assignmentId + " is already completed");
        }

        GlobalTask globalTask = assignment.getGlobalTask();

        if (globalTask == null) {
            throw new InvalidTaskStateException(
                    "Task assignment with id " + assignmentId + " has no associated global task");
        }

        assignment.setCompletedAt(LocalDateTime.now());

        globalTask.setStatus(TaskStatus.COMPLETED);
        globalTaskRepository.save(globalTask);

        assignment = taskAssignmentRepository.save(assignment);

        return EntityDtoMapper.toTaskAssignmentResponse(assignment);
    }

    @Transactional
    public void generateCompletionNotifications() {
        LocalDateTime now = LocalDateTime.now();

        List<PersonalTask> overdueTasks =
                personalTaskRepository.findOverdueIncompleteTasks(now, PersonalTaskStatus.COMPLETED);

        for (PersonalTask task : overdueTasks) {

            if (task.getAgent() == null) {
                continue;
            }

            String message = "Please confirm completion of task: " + task.getTaskName();

            boolean alreadyNotified = notificationRepository
                    .existsByAgentIdAndMessageAndStatus(
                            task.getAgent().getId(),
                            message,
                            NotificationStatus.PENDING
                    );

            if (alreadyNotified) {
                continue;
            }

            Notification notification = Notification.builder()
                    .message(message)
                    .createdAt(now)
                    .status(NotificationStatus.PENDING)
                    .agent(task.getAgent())
                    .build();

            notificationRepository.save(notification);
        }
    }

    @Transactional
    public NotificationResponse acknowledgeNotification(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Notification not found with id: " + notificationId));

        notification.setStatus(NotificationStatus.ACKNOWLEDGED);

        notification = notificationRepository.save(notification);

        // Touch lazy agent field while session is open
        String agentName = notification.getAgent() != null
                ? notification.getAgent().getAgentName()
                : null;
        Long agentId = notification.getAgent() != null
                ? notification.getAgent().getId()
                : null;

        return new NotificationResponse(
                notification.getId(),
                notification.getMessage(),
                notification.getCreatedAt(),
                notification.getStatus(),
                agentId,
                agentName
        );
    }
}