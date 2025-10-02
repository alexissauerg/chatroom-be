package com.alexis.chatroom.controller;

import com.alexis.chatroom.dto.MessageRequest;
import com.alexis.chatroom.dto.MessageResponse;
import com.alexis.chatroom.service.MessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
@Tag(name = "Chat", description = "Chat message endpoints")
@SecurityRequirement(name = "bearer-jwt")
public class ChatController {

    private final MessageService messageService;

    @PostMapping("/messages")
    @Operation(summary = "Send a message")
    public ResponseEntity<MessageResponse> sendMessage(
            @Valid @RequestBody MessageRequest request,
            Authentication authentication) {
        String username = authentication.getName();
        MessageResponse response = messageService.sendMessage(username, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/messages")
    @Operation(summary = "Get recent messages")
    public ResponseEntity<List<MessageResponse>> getMessages(
            @RequestParam(defaultValue = "50") int limit) {
        List<MessageResponse> messages = messageService.getRecentMessages(limit);
        return ResponseEntity.ok(messages);
    }
}
