package com.taskapp.task_management_app.service;

import com.taskapp.task_management_app.dto.MessageDto;
import com.taskapp.task_management_app.dto.MessageRequest;
import com.taskapp.task_management_app.model.Message;
import com.taskapp.task_management_app.model.User;
import com.taskapp.task_management_app.model.ChatRoom;
import com.taskapp.task_management_app.repository.MessageRepository;
import com.taskapp.task_management_app.repository.ChatRoomRepository;
import com.taskapp.task_management_app.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

class ChatServiceTest {

    @Mock private MessageRepository messageRepository;
    @Mock private ChatRoomRepository chatRoomRepository;
    @Mock private UserRepository userRepository;
    @Mock private SimpMessagingTemplate messagingTemplate;
    @Mock private SecurityContext securityContext;
    @Mock private Authentication authentication;

    private ChatService chatService;

    @BeforeEach
    @SuppressWarnings("unused")
    void setUp() {
        MockitoAnnotations.openMocks(this);
        chatService = new ChatService(messageRepository, chatRoomRepository, userRepository, messagingTemplate);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("testuser");
        SecurityContextHolder.setContext(securityContext);

        User user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
    }

    @Test
    void sendMessage_success() {
        MessageRequest request = new MessageRequest(1L, "Hello World");
        ChatRoom chatRoom = new ChatRoom(); chatRoom.setId(1L);

        when(chatRoomRepository.findById(1L)).thenReturn(Optional.of(chatRoom));
        when(messageRepository.save(any())).thenAnswer(i -> {
            Message m = i.getArgument(0);
            m.setId(99L);
            return m;
        });

        MessageDto dto = chatService.sendMessage(request);

        assertNotNull(dto.getId());
        assertEquals("Hello World", dto.getContent());
        verify(messagingTemplate).convertAndSend("/topic/chat/1", dto);
    }

    @Test
    void getMessagesByRoom_success() {
        ChatRoom chatRoom = new ChatRoom(); 
        chatRoom.setId(1L);

        User sender = new User();
        sender.setId(1L);
        sender.setUsername("testuser");

        Message msg = new Message(); 
        msg.setId(1L); 
        msg.setContent("Hi!");
        msg.setChatRoom(chatRoom);
        msg.setSender(sender);

        when(chatRoomRepository.findById(1L)).thenReturn(Optional.of(chatRoom));
        when(messageRepository.findByChatRoomId(1L)).thenReturn(List.of(msg));

        List<MessageDto> list = chatService.getMessages(1L);

        assertEquals(1, list.size());
        assertEquals("Hi!", list.get(0).getContent());
    }


}
