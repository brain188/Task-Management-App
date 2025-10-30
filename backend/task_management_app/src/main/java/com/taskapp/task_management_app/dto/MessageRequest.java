package com.taskapp.task_management_app.dto;

import lombok.Data;

@Data
public class MessageRequest {
    private Long chatRoomId;
    private String content;

    public MessageRequest() {}

    public MessageRequest(Long chatRoomId, String content) {
        this.chatRoomId = chatRoomId;
        this.content = content;
    }

}
