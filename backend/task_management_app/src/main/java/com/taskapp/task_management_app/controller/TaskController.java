package com.taskapp.task_management_app.controller;

import com.taskapp.task_management_app.dto.TaskDto;
import com.taskapp.task_management_app.dto.TaskRequest;
import com.taskapp.task_management_app.service.TaskService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "Tasks Management", description = "Endpoint for managing tasks")
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @Operation(
            summary = "Create a new task",
            description = "Creates a new task and assigns it to a team/user if specified.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Task created successfully",
                            content = @Content(schema = @Schema(implementation = TaskDto.class))),
                    @ApiResponse(responseCode = "400", description = "Invalid input")
            }
    )
    @PostMapping
    public ResponseEntity<TaskDto> createTask(@RequestBody TaskRequest request) {
        return ResponseEntity.ok(taskService.createTask(request));
    }

    @Operation(
            summary = "Get task by ID",
            description = "Fetch a specific task by its ID.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Task found",
                            content = @Content(schema = @Schema(implementation = TaskDto.class))),
                    @ApiResponse(responseCode = "404", description = "Task not found")
            }
    )
    @GetMapping("/{id}")
    public ResponseEntity<TaskDto> getTask(@PathVariable Long id) {
        return ResponseEntity.ok(taskService.getTask(id));
    }

     @Operation(
            summary = "Get all tasks",
            description = "Retrieve all tasks with optional filters (status, teamId, assignedUserId).",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Tasks retrieved successfully")
            }
    )
    @GetMapping
    public ResponseEntity<Page<TaskDto>> getAllTasks(Pageable pageable,
                                                @Parameter(description = "Filter tasks by status") @RequestParam(required = false) String status,
                                                @Parameter(description = "Filter tasks by team ID")@RequestParam(required = false) Long teamId,
                                                @Parameter(description = "Filter tasks by assigned user ID")@RequestParam(required = false) Long assignedUserId) {
        return ResponseEntity.ok(taskService.getAllTasks(pageable, status, teamId, assignedUserId));
    }

    @Operation(
            summary = "Update a task",
            description = "Update task details by ID.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Task updated successfully",
                            content = @Content(schema = @Schema(implementation = TaskDto.class))),
                    @ApiResponse(responseCode = "404", description = "Task not found")
            }
    )
    @PutMapping("/{id}")
    public ResponseEntity<TaskDto> updateTask(@PathVariable Long id,
                                            @RequestBody TaskRequest request) {
        return ResponseEntity.ok(taskService.updateTask(id, request));
    }

    @Operation(
            summary = "Delete a task",
            description = "Delete a task by its ID.",
            responses = {
                    @ApiResponse(responseCode = "204", description = "Task deleted successfully"),
                    @ApiResponse(responseCode = "404", description = "Task not found")
            }
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }
}
