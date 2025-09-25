package com.taskapp.task_management_app.controller;

import com.taskapp.task_management_app.dto.AttachmentDto;
import com.taskapp.task_management_app.service.AttachmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/attachments")
@Tag(name = "Attachments", description = "Endpoints for managing task attachments")
@SecurityRequirement(name = "bearerAuth")
public class AttachmentController {

    private final AttachmentService attachmentService;

    public AttachmentController(AttachmentService attachmentService) {
        this.attachmentService = attachmentService;
    }

    @PostMapping("/{taskId}")
    @Operation(summary = "Upload an attachment", description = "Upload a file and attach it to a specific task")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Attachment uploaded successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid file or taskId"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - JWT required"),
            @ApiResponse(responseCode = "404", description = "Task not found")
    })
    public ResponseEntity<AttachmentDto> uploadAttachment(@PathVariable Long taskId, @RequestParam("file") MultipartFile file) throws IOException {
        return ResponseEntity.ok(attachmentService.uploadAttachment(taskId, file));
    }

    @GetMapping("/task/{taskId}")
    @Operation(summary = "Get attachments by task", description = "Retrieve all attachments linked to a specific task")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Attachments retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Task not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - JWT required")
    })
    public ResponseEntity<List<AttachmentDto>> getAttachmentsByTask(@PathVariable Long taskId) {
        return ResponseEntity.ok(attachmentService.getAttachmentsByTask(taskId));
    }

}
