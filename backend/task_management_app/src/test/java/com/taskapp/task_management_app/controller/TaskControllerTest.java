package com.taskapp.task_management_app.controller;

import com.taskapp.task_management_app.dto.TaskDto;
import com.taskapp.task_management_app.service.TaskService;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.data.domain.PageImpl;

@WebMvcTest(TaskController.class)
@AutoConfigureMockMvc(addFilters = false)  // disables Spring Security filters
@ContextConfiguration(classes = {TaskController.class})
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService taskService;

    @Test
    void createTask() throws Exception {
        TaskDto dto = new TaskDto();
        dto.setId(1L);
        dto.setTitle("Task");

        when(taskService.createTask(any())).thenReturn(dto);

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Task\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Task"));
    }

    @Test
    void getAllTasks() throws Exception {
        TaskDto dto1 = new TaskDto();
        dto1.setId(1L);
        dto1.setTitle("Task 1");

        TaskDto dto2 = new TaskDto();
        dto2.setId(2L);
        dto2.setTitle("Task 2");

        when(taskService.getAllTasks(any(Pageable.class), isNull(), isNull(), isNull()))
            .thenReturn(new PageImpl<>(List.of(dto1, dto2)));

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].title").value("Task 1"))
                .andExpect(jsonPath("$.content[1].title").value("Task 2"));
    }

    @Test
    void getTaskById() throws Exception {
        TaskDto dto = new TaskDto();
        dto.setId(1L);
        dto.setTitle("Task 1");

        when(taskService.getTask(eq(1L))).thenReturn(dto);

        mockMvc.perform(get("/api/tasks/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Task 1"));
    }

    @Test
    void updateTask() throws Exception {
        TaskDto updatedDto = new TaskDto();
        updatedDto.setId(1L);
        updatedDto.setTitle("Updated Task");

        when(taskService.updateTask(eq(1L), any())).thenReturn(updatedDto);

        mockMvc.perform(put("/api/tasks/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Updated Task\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Task"));
    }

    @Test
    void deleteTask() throws Exception {
        mockMvc.perform(delete("/api/tasks/1"))
                .andExpect(status().isNoContent());
    }

}
