package com.taskapp.task_management_app.controller;

import com.taskapp.task_management_app.dto.ProjectDto;
import com.taskapp.task_management_app.dto.ProjectRequest;
import com.taskapp.task_management_app.service.ProjectService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
@Tag(name = "Projects", description = "Endpoints for managing projects and their details")
public class ProjectController {

    private static final Logger logger = LoggerFactory.getLogger(ProjectController.class);

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @PostMapping
    @Operation(summary = "Create a project", description = "Create a new project with details provided by the project manager")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Project created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid project data"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - user not authenticated")
    })
    public ResponseEntity<ProjectDto> createProject(@RequestBody ProjectRequest request) {
        logger.info("Creating project with name: {}", request.getName());
        try {
            ProjectDto project = projectService.createProject(request);
            logger.info("Project created successfully with ID: {}", project.getId());
            return ResponseEntity.ok(project);
        } catch (Exception e) {
            logger.error("Failed to create project: {}", request.getName(), e);
            throw e;
        }
    }

    @GetMapping
    @Operation(summary = "Get all projects", description = "Retrieve a list of all projects available in the system")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Projects retrieved successfully"),
            @ApiResponse(responseCode = "204", description = "No projects found")
    })
    public ResponseEntity<List<ProjectDto>> getAllProjects() {
        logger.info("Fetching all projects...");
        List<ProjectDto> projects = projectService.getAllProjects();
        if (projects.isEmpty()) {
            logger.warn("No projects found");
            return ResponseEntity.noContent().build();
        }
        logger.info("{} projects retrieved successfully", projects.size());
        return ResponseEntity.ok(projects);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get project by ID", description = "Retrieve details of a specific project by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Project retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Project not found")
    })
    public ResponseEntity<ProjectDto> getProject(@PathVariable Long id) {
        logger.info("Fetching project with ID: {}", id);
        try {
            ProjectDto project = projectService.getProject(id);
            logger.info("Project retrieved successfully: {}", project.getName());
            return ResponseEntity.ok(project);
        } catch (Exception e) {
            logger.error("Project with ID {} not found", id, e);
            throw e;
        }
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a project", description = "Update project details such as name or description")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Project updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid update request"),
            @ApiResponse(responseCode = "404", description = "Project not found")
    })
    public ResponseEntity<ProjectDto> updateProject(@PathVariable Long id, @RequestBody ProjectRequest request) {
        logger.info("Updating project ID: {}", id);
        try {
            ProjectDto updatedProject = projectService.updateProject(id, request);
            logger.info("Project ID {} updated successfully", id);
            return ResponseEntity.ok(updatedProject);
        } catch (Exception e) {
            logger.error("Error updating project ID: {}", id, e);
            throw e;
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a project", description = "Remove a project by its ID. Related teams may be set to null.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Project deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Project not found")
    })
    public ResponseEntity<Void> deleteProject(@PathVariable Long id) {
        logger.warn("Deleting project with ID: {}", id);
        try {
            projectService.deleteProject(id);
            logger.info("Project ID {} deleted successfully", id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            logger.error("Failed to delete project ID: {}", id, e);
            throw e;
        }
    }

}
