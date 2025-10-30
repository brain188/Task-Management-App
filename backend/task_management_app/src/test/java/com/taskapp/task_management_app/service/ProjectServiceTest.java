package com.taskapp.task_management_app.service;

import com.taskapp.task_management_app.dto.ProjectDto;
import com.taskapp.task_management_app.dto.ProjectRequest;
import com.taskapp.task_management_app.model.Project;
import com.taskapp.task_management_app.model.User;
import com.taskapp.task_management_app.repository.ChatRoomRepository;
import com.taskapp.task_management_app.repository.ProjectRepository;
import com.taskapp.task_management_app.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock 
    private UserRepository userRepository;

    @Mock
    private ChatRoomRepository chatRoomRepository;

    @Mock 
    private SecurityContext securityContext;

    @Mock 
    private Authentication authentication;

    private ProjectService projectService;

    @BeforeEach
    @SuppressWarnings("unused")
    void setUp() {
        MockitoAnnotations.openMocks(this);
        projectService = new ProjectService(projectRepository, userRepository, chatRoomRepository);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("testmanager");
        SecurityContextHolder.setContext(securityContext);

        User user = new User();
        user.setId(1L);
        user.setUsername("testmanager");
        user.setRole("PROJECT_MANAGER");
        when(userRepository.findByUsername("testmanager")).thenReturn(Optional.of(user));
    }

    @Test
    void createProject_success() {
        ProjectRequest request = new ProjectRequest();
        request.setName("Test Project");
        when(projectRepository.save(any())).thenAnswer(i -> {
            Project p = i.getArgument(0);
            p.setId(200L);
            return p;
        });

        ProjectDto dto = projectService.createProject(request);

        assertNotNull(dto.getId());
        assertEquals("Test Project", dto.getName());
    }

    @Test
    void getAllProjects_success() {
        User creator = new User();
        creator.setId(1L);
        creator.setUsername("testmanager");

        Project project = new Project();
        project.setId(1L);
        project.setName("Existing Project");
        project.setCreatedBy(creator); 

        when(projectRepository.findAll()).thenReturn(List.of(project));

        List<ProjectDto> list = projectService.getAllProjects();
        assertEquals(1, list.size());
        assertEquals("Existing Project", list.get(0).getName());
    }


    @Test
    void deleteProject_success() {
        User creator = new User();
        creator.setId(1L);
        creator.setUsername("testmanager");

        Project project = new Project();
        project.setId(1L);
        project.setCreatedBy(creator); 

        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));

        projectService.deleteProject(1L);
        verify(projectRepository).delete(project);
    }

}
