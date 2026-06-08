package kioko.taskapp.task.controller;

import jakarta.validation.Valid;
import kioko.taskapp.task.dto.CreateTaskRequest;
import kioko.taskapp.task.dto.TaskResponse;
import kioko.taskapp.task.model.TaskStatus;
import kioko.taskapp.task.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;


@RestController
@RequestMapping("/api/task")
@RequiredArgsConstructor
public class TaskController {
    private  final TaskService taskService;
    // y en el controller marca el parámetro:
    @PostMapping
    public TaskResponse create(@Valid @RequestBody CreateTaskRequest req) {
        return taskService.create(req);
    }
    @GetMapping
    public List<TaskResponse> getAll(Pageable pageable) {
        return taskService.getAll(pageable);
    }
    @GetMapping("/{id}")
    public TaskResponse getById(@PathVariable UUID id) {
        return taskService.getById(id);
    }
    @PutMapping("/{id}")
    public TaskResponse update(@PathVariable UUID id, CreateTaskRequest req){
        return taskService.update(id, req);
    }
    @PutMapping("/status/{id}")
    public TaskResponse updateStatus(@PathVariable UUID id, TaskStatus req){
        return taskService.updateStatus(id, req);
    }
    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id) {
        taskService.delete(id);
    }
}
