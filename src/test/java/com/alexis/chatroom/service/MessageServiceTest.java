package com.alexis.chatroom.service;

import com.alexis.chatroom.dto.MessageRequest;
import com.alexis.chatroom.dto.MessageResponse;
import com.alexis.chatroom.entity.Message;
import com.alexis.chatroom.repository.MessageRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MessageServiceTest {

    @Mock
    private MessageRepository messageRepository;

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @InjectMocks
    private MessageService messageService;

    @Test
    void testSendMessage() {
        MessageRequest request = new MessageRequest("Hello World");
        Message savedMessage = new Message(1L, Instant.now(), "testuser", "Hello World");
        when(messageRepository.save(any(Message.class))).thenReturn(savedMessage);

        MessageResponse response = messageService.sendMessage("testuser", request);

        assertNotNull(response);
        assertEquals("Hello World", response.getContent());
        assertEquals("testuser", response.getUser());
        verify(messageRepository, times(1)).save(any(Message.class));
        verify(messagingTemplate, times(1)).convertAndSend(anyString(), any(MessageResponse.class));
    }

    @Test
    void testGetRecentMessages() {
        List<Message> messages = Arrays.asList(
                new Message(1L, Instant.now(), "user1", "Message 1"),
                new Message(2L, Instant.now(), "user2", "Message 2")
        );
        when(messageRepository.findAllByOrderByDateDesc(any(PageRequest.class))).thenReturn(messages);

        List<MessageResponse> responses = messageService.getRecentMessages(50);

        assertNotNull(responses);
        assertEquals(2, responses.size());
        assertEquals("Message 1", responses.get(0).getContent());
        assertEquals("Message 2", responses.get(1).getContent());
    }
}
