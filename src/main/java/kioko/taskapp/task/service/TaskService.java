package kioko.taskapp.task.service;
import kioko.taskapp.task.dto.CreateTaskRequest;
import kioko.taskapp.task.dto.TaskResponse;
import kioko.taskapp.task.exeption.ResourceNotFoundException;
import kioko.taskapp.task.mapper.TaskMapper;
import kioko.taskapp.task.model.TaskStatus;
import kioko.taskapp.task.repository.TaskRepository;
import kioko.taskapp.task.model.Task;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;
@RequiredArgsConstructor
@Service

public class TaskService {

    private  final TaskRepository taskRepository;
    private final TaskMapper taskMapper;
    public TaskResponse create(CreateTaskRequest req) {
        Task task = new Task();
        task.setTitle(req.title());
        task.setDescription(req.description());
        return taskMapper.toResponse(taskRepository.save(task));
    }
    public List<TaskResponse> getAll(Pageable pageable) {
        return taskRepository.findAll(pageable).stream().map(taskMapper::toResponse).toList();
    }
    public TaskResponse getById(UUID id) {
        Task task = taskRepository.findById(id).orElseThrow(()-> new ResourceNotFoundException("Task"+id+" not exists"));
        return taskMapper.toResponse(task);
    }
    public TaskResponse updateStatus(UUID id, TaskStatus status) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("do not exists"+id));
        task.setStatus(status);
        return taskMapper.toResponse(taskRepository.save(task));
    }
    public TaskResponse update(UUID id, CreateTaskRequest req) {
        Task t = taskRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("do not exists"+id));
        t.setTitle(req.title());
        t.setDescription(req.description());
        return taskMapper.toResponse(taskRepository.save(t));
    }

    public void delete(UUID id) {
        if (!taskRepository.existsById(id))
            throw new ResourceNotFoundException("do not exists"+id);
        taskRepository.deleteById(id);
    }

}
