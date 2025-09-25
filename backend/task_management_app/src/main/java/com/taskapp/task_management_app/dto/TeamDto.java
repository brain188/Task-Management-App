package com.taskapp.task_management_app.dto;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

@Data
public class TeamDto {

    private Long id;
    private String name;
    private List<Long> memberIds;
    private LocalDateTime createdAt;

}
