package com.scheduler.task_scheduler.repository;

import com.scheduler.task_scheduler.entity.Agent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AgentRepository
        extends JpaRepository<Agent, Long> {
}