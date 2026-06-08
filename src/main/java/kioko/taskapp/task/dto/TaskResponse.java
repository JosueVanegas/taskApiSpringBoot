package kioko.taskapp.task.dto;

import kioko.taskapp.task.model.TaskStatus;

import java.util.UUID;

public record TaskResponse(UUID id, String title, String description, TaskStatus status) {}

