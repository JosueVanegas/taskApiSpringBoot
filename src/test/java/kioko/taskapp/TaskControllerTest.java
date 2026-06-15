package kioko.taskapp;

import com.fasterxml.jackson.databind.ObjectMapper;
import kioko.taskapp.task.controller.TaskController;
import kioko.taskapp.task.dto.CreateTaskRequest;
import kioko.taskapp.task.dto.TaskResponse;
import kioko.taskapp.task.exception.ResourceNotFoundException;
import kioko.taskapp.task.model.TaskStatus;
import kioko.taskapp.task.service.TaskService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TaskController.class)
class TaskControllerTest {

    @Autowired
    MockMvc mockMvc;
    @MockitoBean
    TaskService taskService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final UUID ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    @Test
    void getById_returns200() throws Exception {
        when(taskService.getById(ID))
                .thenReturn(new TaskResponse(ID, "Taskita", "description test", TaskStatus.TODO));

        mockMvc.perform(get("/api/tasks/{id}", ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Taskita"))
                .andExpect(jsonPath("$.status").value("TODO"));
    }

    @Test
    void getById_returns404_whenNotFound() throws Exception {
        when(taskService.getById(ID)).thenThrow(ResourceNotFoundException.task(ID));

        mockMvc.perform(get("/api/tasks/{id}", ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void create_returns201() throws Exception {
        CreateTaskRequest req = new CreateTaskRequest("Taskita", "description test");
        when(taskService.create(any()))
                .thenReturn(new TaskResponse(ID, "Taskita", "description test", TaskStatus.TODO));

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(ID.toString()));
    }

    @Test
    void create_returns400_whenTitleBlank() throws Exception {
        CreateTaskRequest req = new CreateTaskRequest("", "description test");

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void update_returns200() throws Exception {
        CreateTaskRequest req = new CreateTaskRequest("new title", "new description");
        when(taskService.update(eq(ID), any()))
                .thenReturn(new TaskResponse(ID, "new title", "new description", TaskStatus.TODO));

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .put("/api/tasks/{id}", ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("new title"));
    }

    @Test
    void updateStatus_returns200() throws Exception {
        when(taskService.updateStatus(ID, TaskStatus.DONE))
                .thenReturn(new TaskResponse(ID, "Taskita", "description test", TaskStatus.DONE));

        mockMvc.perform(patch("/api/tasks/{id}/status", ID).param("status", "DONE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DONE"));
    }

    @Test
    void delete_returns204() throws Exception {
        mockMvc.perform(delete("/api/tasks/{id}", ID))
                .andExpect(status().isNoContent());

        verify(taskService).delete(ID);
    }
}
