package com.scheduler.task_scheduler.repository;

import com.scheduler.task_scheduler.entity.TaskAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskAssignmentRepository
        extends JpaRepository<TaskAssignment, Long> {
}