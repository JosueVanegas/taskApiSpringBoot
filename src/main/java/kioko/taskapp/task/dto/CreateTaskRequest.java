package kioko.taskapp.task.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateTaskRequest(
        @NotBlank(message = "title is required")
        @Size(max = 120, message = "the limit is 120 characters")
        String title,
        @Size(max = 300, message = "the limit is 300 characters")
        String description
) {}

