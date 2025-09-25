package com.taskapp.task_management_app.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class CommentDto {

    private Long id;
    private Long taskId;
    private Long userId;
    private String comment;
    private LocalDateTime createdAt;

}
