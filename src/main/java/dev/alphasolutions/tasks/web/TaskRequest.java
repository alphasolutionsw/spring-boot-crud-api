package dev.alphasolutions.tasks.web;

import dev.alphasolutions.tasks.domain.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record TaskRequest(
        @NotBlank(message = "title is required")
        @Size(max = 120, message = "title must be 120 characters or fewer")
        String title,

        @Size(max = 1000, message = "description must be 1000 characters or fewer")
        String description,

        TaskStatus status,

        LocalDate dueDate
) {
}
