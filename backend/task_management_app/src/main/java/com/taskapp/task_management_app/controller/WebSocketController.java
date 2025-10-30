package com.taskapp.task_management_app.controller;

import com.taskapp.task_management_app.dto.TaskDto;
import com.taskapp.task_management_app.dto.CommentDto;
import com.taskapp.task_management_app.dto.AttachmentDto;
import com.taskapp.task_management_app.dto.MessageDto;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

/**
 * WebSocket controller that handles real-time updates for tasks, comments, chats, and attachments.
 * Clients can subscribe to topics and receive updates when events occur.
 */

@Controller
public class WebSocketController {

    @MessageMapping("/task/update")
    @SendTo("/topic/tasks")
    public TaskDto broadcastTaskUpdate(TaskDto taskDto) {
        return taskDto;
    }

    @MessageMapping("/comment/add")
    @SendTo("/topic/comments/{taskId}")
    public CommentDto broadcastComment(CommentDto commentDto) {
        return commentDto;
    }

    @MessageMapping("/attachment/add")
    @SendTo("/topic/attachments/{taskId}")
    public AttachmentDto broadcastAttachment(AttachmentDto attachmentDto) {
        return attachmentDto;
    }

    @MessageMapping("/chat/send")
    @SendTo("/topic/chat/{roomId}")
    public MessageDto broadcastChatMessage(MessageDto messageDto) {
        return messageDto;
    }

}
