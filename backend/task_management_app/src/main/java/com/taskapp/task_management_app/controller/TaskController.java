package com.taskapp.task_management_app.controller;

import com.taskapp.task_management_app.dto.TaskDto;
import com.taskapp.task_management_app.dto.TaskRequest;
import com.taskapp.task_management_app.service.TaskService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

    private static final Logger logger = LoggerFactory.getLogger(TaskController.class);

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
        logger.info("Creating task with title: {}", request.getTitle());
        try {
            TaskDto task = taskService.createTask(request);
            logger.info("Task created successfully with ID: {}", task.getId());
            return ResponseEntity.ok(task);
        } catch (Exception e) {
            logger.error("Error creating task: {}", request.getTitle(), e);
            throw e;
        }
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
        logger.info("Fetching task with ID: {}", id);
        try {
            TaskDto task = taskService.getTask(id);
            logger.info("Task found: {}", task.getTitle());
            return ResponseEntity.ok(task);
        } catch (Exception e) {
            logger.error("Task with ID {} not found", id, e);
            throw e;
        }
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
        logger.info("Fetching all tasks with filters - status: {}, teamId: {}, assignedUserId: {}", status, teamId, assignedUserId);
        Page<TaskDto> tasks = taskService.getAllTasks(pageable, status, teamId, assignedUserId);

        if (tasks == null || tasks.isEmpty()) {
            logger.warn("No tasks found or null returned by service");
            return ResponseEntity.noContent().build();
        }
        logger.info("Retrieved {} tasks", tasks.getTotalElements());
        return ResponseEntity.ok(tasks);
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
    public ResponseEntity<TaskDto> updateTask(@PathVariable Long id, @RequestBody TaskRequest request) {
        logger.info("Updating task ID: {}", id);
        try {
            TaskDto updatedTask = taskService.updateTask(id, request);
            logger.info("Task ID {} updated successfully", id);
            return ResponseEntity.ok(updatedTask);
        } catch (Exception e) {
            logger.error("Error updating task ID: {}", id, e);
            throw e;
        }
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
        logger.warn("Deleting task with ID: {}", id);
        try {
            taskService.deleteTask(id);
            logger.info("Task ID {} deleted successfully", id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            logger.error("Error deleting task ID: {}", id, e);
            throw e;
        }
    }
}
