package com.taskapp.task_management_app.controller;

import com.taskapp.task_management_app.dto.ProjectDto;
import com.taskapp.task_management_app.service.ProjectService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ProjectController.class)
@AutoConfigureMockMvc(addFilters = false)  // disables Spring Security filters
@ContextConfiguration(classes = {ProjectController.class})  // load only controller
class ProjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProjectService projectService;

    @Test
    void createProject() throws Exception {
        ProjectDto dto = new ProjectDto();
        dto.setId(1L);
        dto.setName("Project");

        when(projectService.createProject(any())).thenReturn(dto);

        mockMvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Project\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Project"));
    }

    @Test
    void getAllProjects() throws Exception {
        ProjectDto dto1 = new ProjectDto();
        dto1.setId(1L);
        dto1.setName("Alpha");

        ProjectDto dto2 = new ProjectDto();
        dto2.setId(2L);
        dto2.setName("Beta");

        when(projectService.getAllProjects()).thenReturn(List.of(dto1, dto2));

        mockMvc.perform(get("/api/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Alpha"));
    }

    @Test
    void getProjectById() throws Exception {
        ProjectDto dto = new ProjectDto();
        dto.setId(1L);
        dto.setName("Project");

        when(projectService.getProject(eq(1L))).thenReturn(dto);

        mockMvc.perform(get("/api/projects/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Project"));
    }

    @Test
    void updateProject() throws Exception {
        ProjectDto updated = new ProjectDto();
        updated.setId(1L);
        updated.setName("Updated Project");

        when(projectService.updateProject(eq(1L), any())).thenReturn(updated);

        mockMvc.perform(put("/api/projects/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Updated Project\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Project"));
    }


    @Test
    void deleteProject() throws Exception {
        mockMvc.perform(delete("/api/projects/1"))
                .andExpect(status().isNoContent());
    }

}
