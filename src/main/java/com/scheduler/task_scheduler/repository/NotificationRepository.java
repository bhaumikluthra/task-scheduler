package com.scheduler.task_scheduler.repository;

import com.scheduler.task_scheduler.entity.Notification;
import com.scheduler.task_scheduler.entity.NotificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    List<Notification> findByAgentIdAndStatus(Long agentId, NotificationStatus status);

    boolean existsByAgentIdAndMessageAndStatus(Long agentId, String message, NotificationStatus status);
}