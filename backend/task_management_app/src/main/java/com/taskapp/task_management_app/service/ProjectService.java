package com.taskapp.task_management_app.service;

import com.taskapp.task_management_app.dto.ProjectDto;
import com.taskapp.task_management_app.dto.ProjectRequest;
import com.taskapp.task_management_app.model.ChatRoom;
import com.taskapp.task_management_app.model.Project;
import com.taskapp.task_management_app.model.User;
import com.taskapp.task_management_app.repository.ChatRoomRepository;
import com.taskapp.task_management_app.repository.ProjectRepository;
import com.taskapp.task_management_app.repository.UserRepository;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProjectService extends BaseService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final ChatRoomRepository chatRoomRepository;


    public ProjectService(ProjectRepository projectRepository,
                            UserRepository userRepository, 
                            ChatRoomRepository chatRoomRepository) {
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.chatRoomRepository = chatRoomRepository;
    }

    public ProjectDto createProject(ProjectRequest request) {
        User currentUser = getCurrentUser();
        logger.info("User '{}' is attempting to create a new project '{}'",
                    currentUser.getUsername(), request.getName());

        if (!"PROJECT_MANAGER".equals(currentUser.getRole())) {
            logger.warn("User '{}' is not authorized to create projects", currentUser.getUsername());
            throw new RuntimeException("Only PROJECT_MANAGER can create projects");
        }

        Project project = new Project();
        project.setName(request.getName());
        project.setDescription(request.getDescription());
        project.setCreatedBy(currentUser);
        project = projectRepository.save(project);

        // general chat room for project
        ChatRoom chatRoom = new ChatRoom();
        chatRoom.setName(project.getName() + " General");
        chatRoom.setProject(project);
        // team_id is null for project-wide general chat room
        chatRoomRepository.save(chatRoom);

        logger.info("Project '{}' created successfully by '{}'", 
                    project.getName(), currentUser.getUsername());
        return mapToDto(project);
    }

    public ProjectDto getProject(Long id) {
        logger.info("Fetching project with ID: {}", id);
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error("Project with ID {} not found", id);
                    return new RuntimeException("Project not found");
                });
        return mapToDto(project);
    }

    public List<ProjectDto> getAllProjects() {
        logger.info("Fetching all projects for current user context");
        List<Project> projects = projectRepository.findAll();

        if (projects.isEmpty()) {
            logger.warn("No projects found in the system");
        } else {
            logger.info("{} projects found", projects.size());
        }

        return projects.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public ProjectDto updateProject(Long id, ProjectRequest request) {
        logger.info("Updating project with ID: {}", id);
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error("Project with ID {} not found", id);
                    return new RuntimeException("Project not found");
                });

        User currentUser = getCurrentUser();
        if (!project.getCreatedBy().getId().equals(currentUser.getId())) {
            logger.warn("User '{}' is not authorized to update project '{}'", 
                            currentUser.getUsername(), project.getName());
            throw new RuntimeException("Only project creator can update project");
        }

        if (request.getName() != null) project.setName(request.getName());
        if (request.getDescription() != null) project.setDescription(request.getDescription());
        project.setUpdatedAt(LocalDateTime.now());
        project = projectRepository.save(project);

        logger.info("Project '{}' updated successfully", project.getName());
        return mapToDto(project);
    }

    public void deleteProject(Long id) {
        logger.warn("Attempting to delete project with ID: {}", id);
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error("Project with ID {} not found", id);
                    return new RuntimeException("Project not found");
                });

        User currentUser = getCurrentUser();
        if (!project.getCreatedBy().getId().equals(currentUser.getId())) {
            logger.warn("User '{}' attempted to delete unauthorized project '{}'", 
                            currentUser.getUsername(), project.getName());
            throw new RuntimeException("Only project creator can delete project");
        }

        projectRepository.delete(project);
        logger.info("Project '{}' deleted successfully", project.getName());
    }

    private ProjectDto mapToDto(Project project) {
        ProjectDto dto = new ProjectDto();
        dto.setId(project.getId());
        dto.setName(project.getName());
        dto.setDescription(project.getDescription());
        dto.setCreatedBy(project.getCreatedBy().getId());
        dto.setCreatedAt(project.getCreatedAt());
        dto.setUpdatedAt(project.getUpdatedAt());
        return dto;
    }

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        logger.debug("Fetching current authenticated user: {}", username);
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Current user not found"));
    }

}
