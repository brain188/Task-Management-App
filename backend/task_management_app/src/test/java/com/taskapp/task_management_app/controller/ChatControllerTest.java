package com.taskapp.task_management_app.controller;

import com.taskapp.task_management_app.dto.MessageDto;
import com.taskapp.task_management_app.service.ChatService;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ChatController.class)
@AutoConfigureMockMvc(addFilters = false)  // disables Spring Security filters
@ContextConfiguration(classes = {ChatController.class})
class ChatControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ChatService chatService;

    @Test
    void sendMessage() throws Exception {
        MessageDto dto = new MessageDto();
        dto.setId(1L);
        dto.setContent("Hello");

        when(chatService.sendMessage(any())).thenReturn(dto);

        mockMvc.perform(post("/api/chats/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"chatRoomId\":1,\"content\":\"Hello\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.content").value("Hello"));
    }

    @Test
    void getMessagesByChatRoom() throws Exception {
        MessageDto msg1 = new MessageDto();
        msg1.setId(1L);
        msg1.setContent("Hello");

        MessageDto msg2 = new MessageDto();
        msg2.setId(2L);
        msg2.setContent("Hi");

        when(chatService.getMessages(eq(1L))).thenReturn(List.of(msg1, msg2));

        mockMvc.perform(get("/api/chats/rooms/1/messages"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].content").value("Hello"));
    }

    @Test
    void deleteMessage() throws Exception {
        mockMvc.perform(delete("/api/chats/messages/1"))
                .andExpect(status().isNoContent());
    }

}
