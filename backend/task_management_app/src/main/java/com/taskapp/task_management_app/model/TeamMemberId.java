package com.taskapp.task_management_app.model;

import java.io.Serializable;
import java.util.Objects;

import lombok.Data;

@Data
public class TeamMemberId implements Serializable {

    private Long team;
    private Long user;

    public TeamMemberId() {}

    public TeamMemberId(Long team, Long user) {
        this.team = team;
        this.user = user;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TeamMemberId that = (TeamMemberId) o;
        return Objects.equals(team, that.team) && Objects.equals(user, that.user);
    }

    @Override
    public int hashCode() {
        return Objects.hash(team, user);
    }

}
