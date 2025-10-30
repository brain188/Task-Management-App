package com.taskapp.task_management_app.dto;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class MessageDto {
    private Long id;
    private Long chatRoomId;
    private Long senderId;
    private String content;
    private LocalDateTime createdAt;

}
