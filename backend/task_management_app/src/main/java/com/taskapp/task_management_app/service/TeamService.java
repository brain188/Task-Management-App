package com.taskapp.task_management_app.service;

import java.util.List;
import org.springframework.stereotype.Service;

import com.taskapp.task_management_app.dto.TeamDto;
import com.taskapp.task_management_app.model.Team;
import com.taskapp.task_management_app.model.TeamMember;
import com.taskapp.task_management_app.model.User;
import com.taskapp.task_management_app.repository.TeamMemberRepository;
import com.taskapp.task_management_app.repository.TeamRepository;
import com.taskapp.task_management_app.repository.UserRepository;

@Service
public class TeamService extends BaseService {

    private final TeamRepository teamRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final UserRepository userRepository;

    public TeamService(TeamRepository teamRepository, TeamMemberRepository teamMemberRepository, UserRepository userRepository) {
        this.teamRepository = teamRepository;
        this.teamMemberRepository = teamMemberRepository;
        this.userRepository = userRepository;
    }

    public TeamDto createTeam(TeamDto request) {
        logger.info("Creating team with name: {}", request.getName());
        if (teamRepository.findByName(request.getName()).isPresent()) {
            logger.warn("Attempt to create team with existing name: {}", request.getName());
            throw new RuntimeException("Team name already exists");
        }

        Team team = new Team();
        team.setName(request.getName());
        team = teamRepository.save(team);
        logger.info("Team created successfully with id: {}", team.getId());

        if (request.getMemberIds() != null) {
            for (Long userId : request.getMemberIds()) {
                User user = userRepository.findById(userId)
                        .orElseThrow(() -> {
                            logger.error("User with id {} not found while adding to team", userId);
                            return new RuntimeException("User not found");
                        });
                TeamMember teamMember = new TeamMember();
                teamMember.setTeam(team);
                teamMember.setUser(user);
                teamMemberRepository.save(teamMember);
                logger.debug("Added user {} to team {}", userId, team.getId());
            }
        }

        return mapToDto(team);
    }

    public TeamDto getTeam(Long id) {
        logger.info("Retrieving team with id: {}", id);
        Team team = teamRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Team with id {} not found", id);
                    return new RuntimeException("Team not found");
                });
        return mapToDto(team);
    }

    public void deleteTeam(Long id) {
        logger.info("Deleting team with id: {}", id);
        Team team = teamRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Team with id {} not found for deletion", id);
                    return new RuntimeException("Team not found");
                });
        teamRepository.delete(team);
        logger.info("Team with id {} deleted successfully", id);
    }

    // Converts a Team object to a TeamDto object (DTO Mapping)
    private TeamDto mapToDto(Team team) {
        TeamDto dto = new TeamDto();
        dto.setId(team.getId());
        dto.setName(team.getName());
        List<Long> memberIds = teamMemberRepository.findAll().stream()
                .filter(tm -> tm.getTeam().getId().equals(team.getId()))
                .map(tm -> tm.getUser().getId())
                .toList();  // get all user ids that are members of the team
        dto.setMemberIds(memberIds);
        dto.setCreatedAt(team.getCreatedAt());
        return dto;
    }
}
