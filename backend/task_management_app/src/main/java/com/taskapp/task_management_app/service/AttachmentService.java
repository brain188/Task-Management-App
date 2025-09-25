package com.taskapp.task_management_app.service;

import com.taskapp.task_management_app.dto.AttachmentDto;
import com.taskapp.task_management_app.model.Attachment;
import com.taskapp.task_management_app.model.Task;
import com.taskapp.task_management_app.model.User;
import com.taskapp.task_management_app.repository.AttachmentRepository;
import com.taskapp.task_management_app.repository.TaskRepository;
import com.taskapp.task_management_app.repository.UserRepository;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
public class AttachmentService {

    private final AttachmentRepository attachmentRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final String uploadDir = "uploads/";

    public AttachmentService(AttachmentRepository attachmentRepository, TaskRepository taskRepository,
                             UserRepository userRepository, SimpMessagingTemplate messagingTemplate) {
        this.attachmentRepository = attachmentRepository;
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.messagingTemplate = messagingTemplate;
        try {
            Files.createDirectories(Paths.get(uploadDir));
        } catch (IOException e) {
            throw new RuntimeException("Could not create upload directory", e);
        }
    }

    public AttachmentDto uploadAttachment(Long taskId, MultipartFile file) throws IOException {
        User currentUser = getCurrentUser();
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        String originalFileName = file.getOriginalFilename();
        String fileExtension = originalFileName != null && originalFileName.contains(".")
                ? originalFileName.substring(originalFileName.lastIndexOf("."))
                : "";
        String fileName = UUID.randomUUID() + fileExtension;
        Path filePath = Paths.get(uploadDir, fileName);
        Files.write(filePath, file.getBytes());

        Attachment attachment = new Attachment();
        attachment.setTask(task);
        attachment.setUser(currentUser);
        attachment.setUploadedAt(LocalDateTime.now());
        attachment.setFilePath(filePath.toString());
        attachment = attachmentRepository.save(attachment);

        AttachmentDto dto = mapToDto(attachment);
        messagingTemplate.convertAndSend("/topic/attachments/" + taskId, dto);
        return dto;
    }

    public List<AttachmentDto> getAttachmentsByTask(Long taskId) {
        return attachmentRepository.findByTaskId(taskId).stream()
                .map(this::mapToDto)
                .toList();
    }

    private AttachmentDto mapToDto(Attachment attachment) {
        AttachmentDto dto = new AttachmentDto();
        dto.setId(attachment.getId());
        dto.setTaskId(attachment.getTask().getId());
        dto.setUserId(attachment.getUser().getId());
        dto.setFilePath(attachment.getFilePath());
        dto.setUploadedAt(attachment.getUploadedAt());
        return dto;
    }

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Current user not found"));
    }
}