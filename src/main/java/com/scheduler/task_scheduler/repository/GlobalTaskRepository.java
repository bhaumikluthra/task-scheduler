package com.scheduler.task_scheduler.repository;

import com.scheduler.task_scheduler.entity.GlobalTask;
import com.scheduler.task_scheduler.entity.TaskStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface GlobalTaskRepository extends JpaRepository<GlobalTask, Long> {

    List<GlobalTask> findByStatusOrderByDurationMinutesAsc(TaskStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT g FROM GlobalTask g
            WHERE g.status = :status
            ORDER BY g.durationMinutes ASC
            """)
    List<GlobalTask> findByStatusOrderByDurationMinutesAscForUpdate(@Param("status") TaskStatus status);
}