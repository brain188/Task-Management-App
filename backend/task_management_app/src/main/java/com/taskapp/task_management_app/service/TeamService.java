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
public class TeamService {

    private final TeamRepository teamRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final UserRepository userRepository;

    public TeamService(TeamRepository teamRepository, TeamMemberRepository teamMemberRepository, UserRepository userRepository) {
        this.teamRepository = teamRepository;
        this.teamMemberRepository = teamMemberRepository;
        this.userRepository = userRepository;
    }

    public TeamDto createTeam(TeamDto request) {
        if (teamRepository.findByName(request.getName()).isPresent()) {
            throw new RuntimeException("Team name already exists");
        }

        Team team = new Team();
        team.setName(request.getName());
        team = teamRepository.save(team);

        if (request.getMemberIds() != null) {
            for (Long userId : request.getMemberIds()) {
                User user = userRepository.findById(userId)
                        .orElseThrow(() -> new RuntimeException("User not found"));
                TeamMember teamMember = new TeamMember();
                teamMember.setTeam(team);
                teamMember.setUser(user);
                teamMemberRepository.save(teamMember);
            }
        }

        return mapToDto(team);
    }

    public TeamDto getTeam(Long id) {
        Team team = teamRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Team not found"));
        return mapToDto(team);
    }

    public void deleteTeam(Long id) {
        Team team = teamRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Team not found"));
        teamRepository.delete(team);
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
        return dto;
    }
}
