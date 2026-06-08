package kioko.taskapp;


import kioko.taskapp.task.controller.TaskController;
import kioko.taskapp.task.dto.TaskResponse;
import kioko.taskapp.task.model.TaskStatus;
import kioko.taskapp.task.service.TaskService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TaskController.class)
class TaskControllerTest {
    @Autowired
    MockMvc mockMvc;
    @MockitoBean
    TaskService taskService;

    @Test
    void getById_devuelve200() throws Exception {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000001");

        when(taskService.getById(id))
                .thenReturn(new TaskResponse(id, "Taskita", "description test", TaskStatus.TODO));

        mockMvc.perform(get("/api/task/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Taskita"));
    }
}