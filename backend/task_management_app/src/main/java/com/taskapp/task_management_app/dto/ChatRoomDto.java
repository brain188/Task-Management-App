package com.taskapp.task_management_app.dto;

import lombok.Data;

@Data
public class ChatRoomDto {
    private Long id;
    private String name;
    private Long projectId;
    private Long teamId;

}
