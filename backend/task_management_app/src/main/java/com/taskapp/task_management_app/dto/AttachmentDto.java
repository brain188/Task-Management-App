package com.taskapp.task_management_app.dto;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class AttachmentDto {

    private Long id;
    private Long userId;
    private Long taskId;
    private String filePath;
    private LocalDateTime uploadedAt;

}
