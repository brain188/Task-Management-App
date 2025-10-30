package com.taskapp.task_management_app.service;

import com.taskapp.task_management_app.dto.TaskDto;
import com.taskapp.task_management_app.dto.TaskRequest;
import com.taskapp.task_management_app.model.Task;
import com.taskapp.task_management_app.model.User;
import com.taskapp.task_management_app.model.Team;
import com.taskapp.task_management_app.repository.TaskRepository;
import com.taskapp.task_management_app.repository.UserRepository;
import com.taskapp.task_management_app.repository.UserTaskRepository;
import com.taskapp.task_management_app.repository.TeamRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;


class TaskServiceTest {

    @Mock 
    private TaskRepository taskRepository;

    @Mock 
    private UserRepository userRepository;

    @Mock 
    private TeamRepository teamRepository;

    @Mock
    private UserTaskRepository userTaskRepository;

    @Mock 
    private SimpMessagingTemplate messagingTemplate;

    @Mock 
    private SecurityContext securityContext;

    @Mock 
    private Authentication authentication;

    private TaskService taskService;

    @BeforeEach
    @SuppressWarnings("unused")
    void setUp() {
        MockitoAnnotations.openMocks(this);
        taskService = new TaskService(taskRepository,userRepository, userTaskRepository, teamRepository, messagingTemplate);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("testuser");
        SecurityContextHolder.setContext(securityContext);

        User user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
    }

    @Test
    void createTask_success() {
        TaskRequest request = new TaskRequest("Test Task", "desc", "status", "priority", LocalDateTime.parse("2024-01-01T00:00:00"), List.of(), 1L);
        Team team = new Team(); team.setId(1L);

        when(teamRepository.findById(1L)).thenReturn(Optional.of(team));
        when(taskRepository.save(any())).thenAnswer(i -> {
            Task t = i.getArgument(0);
            t.setId(100L);
            return t;
        });

        TaskDto dto = taskService.createTask(request);

        assertNotNull(dto.getId());
        assertEquals("Test Task", dto.getTitle());
        verify(messagingTemplate).convertAndSend("/topic/tasks", dto);
    }

    @Test
    void getTasks_pagination_success() {
        User creator = new User();
        creator.setId(1L);
        creator.setUsername("testuser");

        Task task = new Task();
        task.setId(1L);
        task.setTitle("Paginated Task");
        task.setCreatedBy(creator);

        Page<Task> page = new PageImpl<>(List.of(task));

        when(taskRepository.findByFilters(any(), any(), any())).thenReturn(page);
        when(taskRepository.findAll(any(PageRequest.class))).thenReturn(page);

        Page<TaskDto> result = taskService.getAllTasks(PageRequest.of(0, 10), null, null, null);
        assertEquals(1, result.getTotalElements());
    }

    @Test
    void updateTask_success() {
        User creator = new User();
        creator.setId(1L);
        creator.setUsername("testuser");

        Task existing = new Task();
        existing.setId(1L);
        existing.setTitle("Old Title");
        existing.setCreatedBy(creator); 

        Team team = new Team();
        team.setId(1L); 
        when(teamRepository.findById(1L)).thenReturn(Optional.of(team)); 

        when(taskRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(taskRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        TaskRequest update = new TaskRequest(
                "New Title", "Updated", "IN_PROGRESS", "HIGH",
                LocalDateTime.now(), List.of(), 1L
        );

        TaskDto dto = taskService.updateTask(1L, update);

        assertEquals("New Title", dto.getTitle());
    }

    @Test
    void deleteTask_success() {
        User creator = new User();
        creator.setId(1L);
        creator.setUsername("testuser");

        Task task = new Task();
        task.setId(1L);
        task.setCreatedBy(creator); 

        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        taskService.deleteTask(1L);
        verify(taskRepository).delete(task);
    }

}