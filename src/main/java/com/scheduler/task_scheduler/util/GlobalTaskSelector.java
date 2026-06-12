package com.scheduler.task_scheduler.util;

import com.scheduler.task_scheduler.entity.GlobalTask;

import java.util.List;
import java.util.Optional;

public final class GlobalTaskSelector {

    public static Optional<GlobalTask> findLargestFittingTask(
            List<GlobalTask> tasksSortedByDurationAsc, int gapMinutes) {

        if (tasksSortedByDurationAsc == null || tasksSortedByDurationAsc.isEmpty()) {
            return Optional.empty();
        }

        int low = 0;
        int high = tasksSortedByDurationAsc.size() - 1;
        int resultIndex = -1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            int midDuration = tasksSortedByDurationAsc.get(mid).getDurationMinutes();

            if (midDuration <= gapMinutes) {
                resultIndex = mid;
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }

        if (resultIndex == -1) {
            return Optional.empty();
        }

        return Optional.of(tasksSortedByDurationAsc.get(resultIndex));
    }
}