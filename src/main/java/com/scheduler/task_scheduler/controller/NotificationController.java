package com.scheduler.task_scheduler.controller;

import com.scheduler.task_scheduler.dto.NotificationResponse;
import com.scheduler.task_scheduler.entity.NotificationStatus;
import com.scheduler.task_scheduler.mapper.EntityDtoMapper;
import com.scheduler.task_scheduler.repository.NotificationRepository;
import com.scheduler.task_scheduler.service.TaskSchedulerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationRepository notificationRepository;
    private final TaskSchedulerService taskSchedulerService;

    @GetMapping("/agent/{agentId}/pending")
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public ResponseEntity<List<NotificationResponse>> getPendingNotifications(@PathVariable Long agentId) {

        List<NotificationResponse> notifications = notificationRepository
                .findByAgentIdAndStatus(agentId, NotificationStatus.PENDING)
                .stream()
                .map(EntityDtoMapper::toNotificationResponse)
                .toList();

        return ResponseEntity.ok(notifications);
    }

    @PostMapping("/{notificationId}/acknowledge")
    public ResponseEntity<NotificationResponse> acknowledgeNotification(@PathVariable Long notificationId) {

        NotificationResponse response = taskSchedulerService.acknowledgeNotification(notificationId);

        return ResponseEntity.ok(response);
    }
}