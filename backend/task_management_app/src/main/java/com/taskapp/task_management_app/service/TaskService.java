package com.taskapp.task_management_app.service;

import com.taskapp.task_management_app.dto.TaskDto;
import com.taskapp.task_management_app.dto.TaskRequest;
import com.taskapp.task_management_app.model.Task;
import com.taskapp.task_management_app.model.User;
import com.taskapp.task_management_app.model.UserTask;
import com.taskapp.task_management_app.repository.TaskRepository;
import com.taskapp.task_management_app.repository.UserRepository;
import com.taskapp.task_management_app.repository.UserTaskRepository;
import com.taskapp.task_management_app.repository.TeamRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final UserTaskRepository userTaskRepository;
    private final TeamRepository teamRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public TaskService(TaskRepository taskRepository, UserRepository userRepository,
                       UserTaskRepository userTaskRepository, TeamRepository teamRepository,
                       SimpMessagingTemplate messagingTemplate) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.userTaskRepository = userTaskRepository;
        this.teamRepository = teamRepository;
        this.messagingTemplate = messagingTemplate;
    }

    public TaskDto createTask(TaskRequest request) {
        User currentUser = getCurrentUser();

        Task task = new Task();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setStatus(request.getStatus() != null ? request.getStatus() : "TODO");
        task.setPriority(request.getPriority() != null ? request.getPriority() : "NORMAL");
        task.setDueDate(request.getDueDate());
        task.setCreatedBy(currentUser);
        
        if (request.getTeamId() != null) {
            task.setTeam(teamRepository.findById(request.getTeamId())
                    .orElseThrow(() -> new RuntimeException("Team not found")));
        }
        task = taskRepository.save(task);

        if (request.getAssignedUserIds() != null) {
            for (Long userId : request.getAssignedUserIds()) {
                User user = userRepository.findById(userId)
                        .orElseThrow(() -> new RuntimeException(" Assigned user not found"));
                UserTask userTask = new UserTask();
                userTask.setUser(user);
                userTask.setTask(task);
                userTaskRepository.save(userTask);
            }
        }

        TaskDto dto = mapToDto(task);
        broadcastUpdate(dto);
        return dto;
    }

    public TaskDto getTask(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));
        return mapToDto(task);
    }

    public Page<TaskDto> getAllTasks(Pageable pageable, String status, Long teamId, Long assignedUserId) {
        if (assignedUserId != null) {
            return taskRepository.findByAssignedUser(assignedUserId, pageable).map(this::mapToDto);
        }
        return taskRepository.findByFilters(status, teamId, pageable).map(this::mapToDto);
    }

    public TaskDto updateTask(Long id, TaskRequest request) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        if (request.getTitle() != null) task.setTitle(request.getTitle());
        if (request.getDescription() != null) task.setDescription(request.getDescription());
        if (request.getStatus() != null) task.setStatus(request.getStatus());
        if (request.getPriority() != null) task.setPriority(request.getPriority());
        if (request.getDueDate() != null) task.setDueDate(request.getDueDate());
        if (request.getTeamId() != null) {
            task.setTeam(teamRepository.findById(request.getTeamId())
                    .orElseThrow(() -> new RuntimeException("Team not found")));
        }
        task.setUpdatedAt(LocalDateTime.now());
        task = taskRepository.save(task);

        if (request.getAssignedUserIds() != null) {
            userTaskRepository.deleteByTask(task);
            for (Long userId : request.getAssignedUserIds()) {
                User user = userRepository.findById(userId)
                        .orElseThrow(() -> new RuntimeException("Assigned user not found"));
                UserTask userTask = new UserTask();
                userTask.setUser(user);
                userTask.setTask(task);
                userTaskRepository.save(userTask);
            }
        }

        TaskDto dto = mapToDto(task);
        broadcastUpdate(dto);
        return dto;
    }

    public void deleteTask(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));
        taskRepository.delete(task);
        TaskDto dto = mapToDto(task);
        dto.setStatus("DELETED");
        broadcastUpdate(dto);
    }

    private TaskDto mapToDto(Task task) {
        TaskDto dto = new TaskDto();
        dto.setId(task.getId());
        dto.setTitle(task.getTitle());
        dto.setDescription(task.getDescription());
        dto.setStatus(task.getStatus());
        dto.setPriority(task.getPriority());
        dto.setDueDate(task.getDueDate());
        dto.setCreatedBy(task.getCreatedBy().getId());
        dto.setTeamId(task.getTeam() != null ? task.getTeam().getId() : null);
        dto.setCreatedAt(task.getCreatedAt());
        dto.setUpdatedAt(task.getUpdatedAt());
        List<Long> assignedUserIds = userTaskRepository.findAll().stream()
                .filter(ut -> ut.getTask().getId().equals(task.getId()))
                .map(ut -> ut.getUser().getId())
                .toList();
        dto.setAssignedUserIds(assignedUserIds);
        return dto;
    }

    private void broadcastUpdate(TaskDto dto) {
        messagingTemplate.convertAndSend("/topic/tasks", dto);
    }

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Current user not found"));
    }

}
