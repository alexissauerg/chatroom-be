package com.alexis.chatroom.service;

import com.alexis.chatroom.dto.MessageRequest;
import com.alexis.chatroom.dto.MessageResponse;
import com.alexis.chatroom.entity.Message;
import com.alexis.chatroom.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageRepository messageRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public MessageResponse sendMessage(String username, MessageRequest request) {
        Message message = new Message();
        message.setDate(Instant.now());
        message.setUser(username);
        message.setContent(request.getContent());
        
        Message savedMessage = messageRepository.save(message);
        
        MessageResponse response = convertToResponse(savedMessage);
        messagingTemplate.convertAndSend("/topic/messages", response);
        
        return response;
    }

    public List<MessageResponse> getRecentMessages(int limit) {
        List<Message> messages = messageRepository.findAllByOrderByDateDesc(PageRequest.of(0, limit));
        return messages.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    private MessageResponse convertToResponse(Message message) {
        return new MessageResponse(
                message.getId(),
                message.getDate(),
                message.getUser(),
                message.getContent()
        );
    }
}
