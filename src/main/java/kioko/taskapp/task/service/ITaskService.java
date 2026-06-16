package kioko.taskapp.task.service;

import kioko.taskapp.task.dto.CreateTaskRequest;
import kioko.taskapp.task.dto.TaskResponse;
import kioko.taskapp.task.model.Task;
import kioko.taskapp.task.model.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface ITaskService {

    public TaskResponse create(CreateTaskRequest req);
    public Page<TaskResponse> getAll(Pageable pageable);
    public TaskResponse getById(UUID id);
    public TaskResponse update(UUID id, CreateTaskRequest req);
    public TaskResponse updateStatus(UUID id, TaskStatus status);
    public void delete(UUID id);
    public Task findOrThrow(UUID id);
}
