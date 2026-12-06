package dev.alphasolutions.tasks.web;

import dev.alphasolutions.tasks.domain.Task;
import dev.alphasolutions.tasks.domain.TaskStatus;

import java.time.Instant;
import java.time.LocalDate;

public record TaskResponse(
        Long id,
        String title,
        String description,
        TaskStatus status,
        LocalDate dueDate,
        Instant createdAt,
        Instant updatedAt
) {
    public static TaskResponse from(Task t) {
        return new TaskResponse(t.getId(), t.getTitle(), t.getDescription(), t.getStatus(),
                t.getDueDate(), t.getCreatedAt(), t.getUpdatedAt());
    }
}
