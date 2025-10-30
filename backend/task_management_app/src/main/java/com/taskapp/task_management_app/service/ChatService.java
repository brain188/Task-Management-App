package com.taskapp.task_management_app.service;

import com.taskapp.task_management_app.dto.MessageDto;
import com.taskapp.task_management_app.dto.MessageRequest;
import com.taskapp.task_management_app.model.Message;
import com.taskapp.task_management_app.model.User;
import com.taskapp.task_management_app.model.ChatRoom;
import com.taskapp.task_management_app.repository.MessageRepository;
import com.taskapp.task_management_app.repository.ChatRoomRepository;
import com.taskapp.task_management_app.repository.UserRepository;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ChatService {

    private final MessageRepository messageRepository;
    private final ChatRoomRepository chatRoomRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public ChatService(MessageRepository messageRepository, ChatRoomRepository chatRoomRepository, UserRepository userRepository, SimpMessagingTemplate messagingTemplate) {
        this.messageRepository = messageRepository;
        this.chatRoomRepository = chatRoomRepository;
        this.userRepository = userRepository;
        this.messagingTemplate = messagingTemplate;
    }

    public MessageDto sendMessage(MessageRequest request) {
        User currentUser = getCurrentUser();

        ChatRoom chatRoom = chatRoomRepository.findById(request.getChatRoomId())
                .orElseThrow(() -> new RuntimeException("Chat room not found"));

        Message message = new Message();
        message.setChatRoom(chatRoom);
        message.setSender(currentUser);
        message.setContent(request.getContent());
        message.setCreatedAt(LocalDateTime.now());
        message = messageRepository.save(message);

        MessageDto dto = mapToDto(message);
        messagingTemplate.convertAndSend("/topic/chat/" + request.getChatRoomId(), dto);
        return dto;
    }

    public List<MessageDto> getMessages(Long roomId) {
        return messageRepository.findByChatRoomId(roomId).stream()
                .map(this::mapToDto)
                .toList();
    }

    /**
     * Deletes a message if it belongs to the currently logged-in user.
     */
    public void deleteMessage(Long messageId) {
        User currentUser = getCurrentUser();

        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("Message not found"));

        // Only the sender can delete their own message
        if (!message.getSender().getId().equals(currentUser.getId())) {
            throw new RuntimeException("You can only delete your own messages");
        }

        messageRepository.delete(message);

        // Notify clients that a message was deleted
        messagingTemplate.convertAndSend("/topic/chat/" + message.getChatRoom().getId() + "/delete", messageId);
    }


    private MessageDto mapToDto(Message message) {
        MessageDto dto = new MessageDto();
        dto.setId(message.getId());
        dto.setChatRoomId(message.getChatRoom().getId());
        dto.setSenderId(message.getSender().getId());
        dto.setContent(message.getContent());
        dto.setCreatedAt(message.getCreatedAt());
        return dto;
    }

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Current user not found"));
    }

}
