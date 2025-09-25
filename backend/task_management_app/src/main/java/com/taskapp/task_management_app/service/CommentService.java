package com.taskapp.task_management_app.service;

import com.taskapp.task_management_app.dto.CommentDto;
import com.taskapp.task_management_app.model.Comment;
import com.taskapp.task_management_app.model.Task;
import com.taskapp.task_management_app.model.User;
import com.taskapp.task_management_app.repository.CommentRepository;
import com.taskapp.task_management_app.repository.TaskRepository;
import com.taskapp.task_management_app.repository.UserRepository;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public CommentService(CommentRepository commentRepository,
                        TaskRepository taskRepository, 
                        UserRepository userRepository, 
                        SimpMessagingTemplate messagingTemplate) {
        this.commentRepository = commentRepository;
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.messagingTemplate = messagingTemplate;
    }

    public CommentDto createComment(CommentDto request) {
        User currentUser = getCurrentUser();
        Task task = taskRepository.findById(request.getTaskId())
                .orElseThrow(() -> new RuntimeException("Task not found"));

        Comment comment = new Comment();
        comment.setTask(task);
        comment.setUser(currentUser);
        comment.setComment(request.getComment());
        comment = commentRepository.save(comment);

        CommentDto dto = mapToDto(comment);
        messagingTemplate.convertAndSend("/topic/comments/" + task.getId(), dto);
        return dto;
    }

    public List<CommentDto> getCommentsByTask(Long taskId) {
        return commentRepository.findByTaskId(taskId).stream()
                .map(this::mapToDto)
                .toList();
    }

    private CommentDto mapToDto(Comment comment) {
        CommentDto dto = new CommentDto();
        dto.setId(comment.getId());
        dto.setTaskId(comment.getTask().getId());
        dto.setUserId(comment.getUser().getId());
        dto.setComment(comment.getComment());
        dto.setCreatedAt(comment.getCreatedAt());
        return dto;
    }

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Current user not found"));
    }

}
