package kioko.taskapp.task.mapper;

import kioko.taskapp.task.dto.TaskResponse;
import kioko.taskapp.task.model.Task;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TaskMapper {
    TaskResponse toResponse(Task task);
}
