package kioko.taskapp.task.service;

import kioko.taskapp.task.dto.CreateTaskRequest;
import kioko.taskapp.task.dto.TaskResponse;
import kioko.taskapp.task.exception.ResourceNotFoundException;
import kioko.taskapp.task.mapper.TaskMapper;
import kioko.taskapp.task.model.Task;
import kioko.taskapp.task.model.TaskStatus;
import kioko.taskapp.task.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TaskService implements ITaskService {

    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;

    @Transactional
    public TaskResponse create(CreateTaskRequest req) {
        Task task = new Task();
        task.setTitle(req.title());
        task.setDescription(req.description());
        return taskMapper.toResponse(taskRepository.save(task));
    }

    @Transactional(readOnly = true)
    public Page<TaskResponse> getAll(Pageable pageable) {
        return taskRepository.findAll(pageable).map(taskMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public TaskResponse getById(UUID id) {
        return taskMapper.toResponse(findOrThrow(id));
    }

    @Transactional
    public TaskResponse update(UUID id, CreateTaskRequest req) {
        Task task = findOrThrow(id);
        task.setTitle(req.title());
        task.setDescription(req.description());
        return taskMapper.toResponse(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse updateStatus(UUID id, TaskStatus status) {
        Task task = findOrThrow(id);
        task.setStatus(status);
        return taskMapper.toResponse(taskRepository.save(task));
    }

    @Transactional
    public void delete(UUID id) {
        if (!taskRepository.existsById(id)) {
            throw ResourceNotFoundException.task(id);
        }
        taskRepository.deleteById(id);
    }

    public Task findOrThrow(UUID id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.task(id));
    }
}
