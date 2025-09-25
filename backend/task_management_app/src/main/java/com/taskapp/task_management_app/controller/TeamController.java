package com.taskapp.task_management_app.controller;

import com.taskapp.task_management_app.dto.TeamDto;
import com.taskapp.task_management_app.service.TeamService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;


@RestController
@RequestMapping("/api/teams")
@Tag(name = "Team Management", description = "Endpoint for managing teams")
@SecurityRequirement(name = "bearerAuth")
public class TeamController {

    private final TeamService teamService;

    public TeamController(TeamService teamService) {
        this.teamService = teamService;
    }

    @PostMapping
    @Operation(summary = "Create a new team",
                description = "Creates a team with optional members")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Team created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - JWT required"),
            @ApiResponse(responseCode = "409", description = "Team name already exists")
    })
    public ResponseEntity<TeamDto> createTeam(@RequestBody TeamDto request) {
        return ResponseEntity.ok(teamService.createTeam(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get team details",
                description = "Retrieve details of a specific team by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Team retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Team not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - JWT required")
    })
    public ResponseEntity<TeamDto> getTeam(@PathVariable Long id) {
        return ResponseEntity.ok(teamService.getTeam(id));
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a team", 
                description = "Deletes a team by ID")
     @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Team deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Team not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - JWT required")
    })
    public ResponseEntity<Void> deleteTeam(@PathVariable Long id) {
        teamService.deleteTeam(id);
        return ResponseEntity.noContent().build();
    }
}
