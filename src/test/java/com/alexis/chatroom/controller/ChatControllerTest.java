package com.alexis.chatroom.controller;

import com.alexis.chatroom.dto.MessageRequest;
import com.alexis.chatroom.dto.MessageResponse;
import com.alexis.chatroom.security.JwtUtil;
import com.alexis.chatroom.service.MessageService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@org.springframework.test.context.ActiveProfiles("test")
class ChatControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private MessageService messageService;

    @MockBean
    private JwtUtil jwtUtil;

    @Test
    @WithMockUser(username = "testuser")
    void testSendMessage() throws Exception {
        MessageRequest request = new MessageRequest("Hello World");
        MessageResponse response = new MessageResponse(1L, Instant.now(), "testuser", "Hello World");
        when(messageService.sendMessage(anyString(), any(MessageRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/chat/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").value("Hello World"))
                .andExpect(jsonPath("$.user").value("testuser"));
    }

    @Test
    void testSendMessageUnauthorized() throws Exception {
        MessageRequest request = new MessageRequest("Hello World");

        mockMvc.perform(post("/api/chat/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "testuser")
    void testGetMessages() throws Exception {
        List<MessageResponse> messages = Arrays.asList(
                new MessageResponse(1L, Instant.now(), "user1", "Message 1"),
                new MessageResponse(2L, Instant.now(), "user2", "Message 2")
        );
        when(messageService.getRecentMessages(anyInt())).thenReturn(messages);

        mockMvc.perform(get("/api/chat/messages")
                        .param("limit", "50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].content").value("Message 1"))
                .andExpect(jsonPath("$[1].content").value("Message 2"));
    }

    @Test
    void testGetMessagesUnauthorized() throws Exception {
        mockMvc.perform(get("/api/chat/messages"))
                .andExpect(status().isForbidden());
    }
}
