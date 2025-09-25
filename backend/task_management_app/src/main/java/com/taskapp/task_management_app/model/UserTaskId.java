package com.taskapp.task_management_app.model;

import java.io.Serializable;
import java.util.Objects;

import lombok.Data;

@Data
public class UserTaskId implements Serializable {

    private Long user;
    private Long task;

    public UserTaskId() {}

    public UserTaskId(Long user, Long task) {
        this.user = user;
        this.task = task;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserTaskId that = (UserTaskId) o;
        return Objects.equals(user, that.user) && Objects.equals(task, that.task);
    }

    @Override
    public int hashCode() {
        return Objects.hash(user, task);
    }

}
 