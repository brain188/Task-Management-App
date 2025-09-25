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

}
