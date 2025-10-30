package com.taskapp.task_management_app.dto;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

@Data
public class TaskRequest {

    private String title;
    private String description;
    private String status;
    private String priority;
    private LocalDateTime dueDate;
    private Long teamId;
    private List<Long> assignedUserIds;

    public TaskRequest() {}

    public TaskRequest(String title, String description, String status, String priority, LocalDateTime dueDate, List<Long> assignedUserIds, Long teamId) {
        this.title = title;
        this.description = description;
        this.status = status;
        this.priority = priority;
        this.dueDate = dueDate;
        this.teamId = teamId;
        this.assignedUserIds = assignedUserIds;
    }

}
