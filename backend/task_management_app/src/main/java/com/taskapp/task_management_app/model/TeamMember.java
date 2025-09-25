package com.taskapp.task_management_app.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "team_members")
@IdClass(TeamMemberId.class)
@Data
public class TeamMember {

    @Id
    @ManyToOne
    @JoinColumn(name = "team_id")
    private Team team;

    @Id
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

}
