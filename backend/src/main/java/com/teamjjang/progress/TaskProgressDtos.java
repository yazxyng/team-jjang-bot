package com.teamjjang.progress;

import jakarta.validation.constraints.*;
import java.time.Instant;

public final class TaskProgressDtos {
    private TaskProgressDtos() {}
    public record Create(@NotNull @Min(0) @Max(100) Integer percent,
                         @NotNull @Size(max = 1000) String note,
                         @Min(1) @Max(100000) Integer remainingHours) {}
    public record View(Long id, int percent, String note, Instant recordedAt, Integer remainingHours) {
        public static View from(TaskProgress progress) {
            return new View(progress.getId(), progress.getPercent(), progress.getNote(), progress.getRecordedAt(), progress.getRemainingHours());
        }
    }
}
