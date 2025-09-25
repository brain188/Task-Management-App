package com.taskapp.task_management_app.dto;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

@Data
public class TaskDto {

    private Long id;
    private String title;
    private String description;
    private String status;
    private String priority;
    private LocalDateTime dueDate;
    private Long createdBy;
    private Long teamId;
    private List<Long> assignedUserIds;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
