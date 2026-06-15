package kioko.taskapp;

import kioko.taskapp.task.dto.CreateTaskRequest;
import kioko.taskapp.task.dto.TaskResponse;
import kioko.taskapp.task.exception.ResourceNotFoundException;
import kioko.taskapp.task.mapper.TaskMapper;
import kioko.taskapp.task.model.Task;
import kioko.taskapp.task.model.TaskStatus;
import kioko.taskapp.task.repository.TaskRepository;
import kioko.taskapp.task.service.TaskService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    TaskRepository taskRepository;
    @Mock
    TaskMapper taskMapper;
    @InjectMocks
    TaskService taskService;

    private static final UUID ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    @Test
    void create_persistsTaskAndReturnsResponse() {
        CreateTaskRequest req = new CreateTaskRequest("Taskita", "description test");
        Task saved = sampleTask(TaskStatus.TODO);
        TaskResponse response = new TaskResponse(ID, "Taskita", "description test", TaskStatus.TODO);

        when(taskRepository.save(any(Task.class))).thenReturn(saved);
        when(taskMapper.toResponse(saved)).thenReturn(response);

        TaskResponse result = taskService.create(req);

        ArgumentCaptor<Task> captor = ArgumentCaptor.forClass(Task.class);
        verify(taskRepository).save(captor.capture());
        assertThat(captor.getValue().getTitle()).isEqualTo("Taskita");
        assertThat(captor.getValue().getDescription()).isEqualTo("description test");
        assertThat(result).isEqualTo(response);
    }

    @Test
    void getAll_mapsEachTask() {
        Pageable pageable = PageRequest.of(0, 10);
        Task task = sampleTask(TaskStatus.TODO);
        Page<Task> page = new PageImpl<>(List.of(task), pageable, 1);
        TaskResponse response = new TaskResponse(ID, "Taskita", "description test", TaskStatus.TODO);

        when(taskRepository.findAll(pageable)).thenReturn(page);
        when(taskMapper.toResponse(task)).thenReturn(response);

        Page<TaskResponse> result = taskService.getAll(pageable);

        assertThat(result.getContent()).containsExactly(response);
        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    @Test
    void getById_returnsResponse_whenExists() {
        Task task = sampleTask(TaskStatus.TODO);
        TaskResponse response = new TaskResponse(ID, "Taskita", "description test", TaskStatus.TODO);

        when(taskRepository.findById(ID)).thenReturn(Optional.of(task));
        when(taskMapper.toResponse(task)).thenReturn(response);

        assertThat(taskService.getById(ID)).isEqualTo(response);
    }

    @Test
    void getById_throws_whenNotExists() {
        when(taskRepository.findById(ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.getById(ID))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(ID.toString());
    }

    @Test
    void update_changesTitleAndDescription() {
        Task task = sampleTask(TaskStatus.TODO);
        CreateTaskRequest req = new CreateTaskRequest("new title", "new description");
        TaskResponse response = new TaskResponse(ID, "new title", "new description", TaskStatus.TODO);

        when(taskRepository.findById(ID)).thenReturn(Optional.of(task));
        when(taskRepository.save(task)).thenReturn(task);
        when(taskMapper.toResponse(task)).thenReturn(response);

        TaskResponse result = taskService.update(ID, req);

        assertThat(task.getTitle()).isEqualTo("new title");
        assertThat(task.getDescription()).isEqualTo("new description");
        assertThat(result).isEqualTo(response);
    }

    @Test
    void update_throws_whenNotExists() {
        CreateTaskRequest req = new CreateTaskRequest("new title", "new description");
        when(taskRepository.findById(ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.update(ID, req))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(taskRepository, never()).save(any());
    }

    @Test
    void updateStatus_changesStatus() {
        Task task = sampleTask(TaskStatus.TODO);
        TaskResponse response = new TaskResponse(ID, "Taskita", "description test", TaskStatus.DONE);

        when(taskRepository.findById(ID)).thenReturn(Optional.of(task));
        when(taskRepository.save(task)).thenReturn(task);
        when(taskMapper.toResponse(task)).thenReturn(response);

        TaskResponse result = taskService.updateStatus(ID, TaskStatus.DONE);

        assertThat(task.getStatus()).isEqualTo(TaskStatus.DONE);
        assertThat(result).isEqualTo(response);
    }

    @Test
    void delete_removesTask_whenExists() {
        when(taskRepository.existsById(ID)).thenReturn(true);

        taskService.delete(ID);

        verify(taskRepository).deleteById(ID);
    }

    @Test
    void delete_throws_whenNotExists() {
        when(taskRepository.existsById(ID)).thenReturn(false);

        assertThatThrownBy(() -> taskService.delete(ID))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(taskRepository, never()).deleteById(any());
    }

    private Task sampleTask(TaskStatus status) {
        return Task.builder()
                .id(ID)
                .title("Taskita")
                .description("description test")
                .status(status)
                .build();
    }
}
