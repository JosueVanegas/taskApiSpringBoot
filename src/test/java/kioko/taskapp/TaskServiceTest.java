package kioko.taskapp;

import kioko.taskapp.task.exeption.ResourceNotFoundException;
import kioko.taskapp.task.mapper.TaskMapper;
import kioko.taskapp.task.repository.TaskRepository;
import kioko.taskapp.task.service.TaskService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    TaskRepository taskRepository;
    @Mock
    TaskMapper taskMapper;
    @InjectMocks
    TaskService taskService;

    @Test
    void getById_lanzaError_siNoExiste() {

        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000001");

        when(taskRepository.findById(id))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.getById(id))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}