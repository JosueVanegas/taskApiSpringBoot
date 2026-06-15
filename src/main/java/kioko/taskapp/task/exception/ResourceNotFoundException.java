package kioko.taskapp.task.exception;

import java.util.UUID;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }

    public static ResourceNotFoundException task(UUID id) {
        return new ResourceNotFoundException("Task " + id + " not found");
    }
}
