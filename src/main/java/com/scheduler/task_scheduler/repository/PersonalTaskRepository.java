package com.scheduler.task_scheduler.repository;

import com.scheduler.task_scheduler.entity.PersonalTask;
import com.scheduler.task_scheduler.entity.PersonalTaskStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface PersonalTaskRepository extends JpaRepository<PersonalTask, Long> {

    @Query("""
        SELECT p
        FROM PersonalTask p
        WHERE p.agent.id = :agentId
          AND p.startTime > :time
        ORDER BY p.startTime ASC
        """)
    List<PersonalTask> findUpcomingTasks(
            @Param("agentId") Long agentId,
            @Param("time") LocalDateTime time
    );

    @Query("""
            SELECT p
            FROM PersonalTask p
            WHERE p.agent.id = :agentId
              AND p.startTime > :time
            ORDER BY p.startTime ASC
            """)
    List<PersonalTask> findNextTasks(
            @Param("agentId") Long agentId,
            @Param("time") LocalDateTime time,
            Pageable pageable
    );

    List<PersonalTask> findByStatus(PersonalTaskStatus status);

    @Query("""
            SELECT p
            FROM PersonalTask p
            WHERE p.endTime <= :now
              AND p.status <> :completedStatus
            """)
    List<PersonalTask> findOverdueIncompleteTasks(
            @Param("now") LocalDateTime now,
            @Param("completedStatus") PersonalTaskStatus completedStatus
    );
}