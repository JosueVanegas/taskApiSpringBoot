package kioko.taskapp;

import kioko.taskapp.task.dto.TaskResponse;
import kioko.taskapp.task.mapper.TaskMapper;
import kioko.taskapp.task.mapper.TaskMapperImpl;
import kioko.taskapp.task.model.Task;
import kioko.taskapp.task.model.TaskStatus;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class TaskMapperTest {

    private final TaskMapper mapper = new TaskMapperImpl();

    @Test
    void toResponse_mapsAllFields() {
        UUID id = UUID.randomUUID();
        Task task = Task.builder()
                .id(id)
                .title("Taskita")
                .description("description test")
                .status(TaskStatus.DOING)
                .build();

        TaskResponse response = mapper.toResponse(task);

        assertThat(response.id()).isEqualTo(id);
        assertThat(response.title()).isEqualTo("Taskita");
        assertThat(response.description()).isEqualTo("description test");
        assertThat(response.status()).isEqualTo(TaskStatus.DOING);
    }

    @Test
    void toResponse_returnsNull_whenSourceNull() {
        assertThat(mapper.toResponse(null)).isNull();
    }
}
