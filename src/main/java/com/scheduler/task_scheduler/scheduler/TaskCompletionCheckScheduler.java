package com.scheduler.task_scheduler.scheduler;

import com.scheduler.task_scheduler.service.TaskSchedulerService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TaskCompletionCheckScheduler {

    private final TaskSchedulerService taskSchedulerService;

    @Scheduled(fixedRate = 60000)
    public void checkForOverdueTasks() {
        taskSchedulerService.generateCompletionNotifications();
    }
}