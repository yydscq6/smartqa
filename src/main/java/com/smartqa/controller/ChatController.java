package com.smartqa.controller;

import com.smartqa.common.Result;
import com.smartqa.dto.ChatDTO;
import com.smartqa.entity.Message;
import com.smartqa.service.ChatService;
import com.smartqa.vo.ConversationVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    /**
     * Send message (SSE stream response)
     */
    @PostMapping(value = "/send", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter send(@Valid @RequestBody ChatDTO dto) {
        return chatService.streamChat(dto);
    }

    /**
     * Get conversation list
     */
    @GetMapping("/conversations")
    public Result<List<ConversationVO>> conversations() {
        return Result.success(chatService.listConversations());
    }

    /**
     * Get message history
     */
    @GetMapping("/messages/{conversationId}")
    public Result<List<Message>> messages(@PathVariable Long conversationId) {
        return Result.success(chatService.getMessages(conversationId));
    }

    /**
     * Delete conversation
     */
    @DeleteMapping("/conversations/{conversationId}")
    public Result<Void> delete(@PathVariable Long conversationId) {
        chatService.deleteConversation(conversationId);
        return Result.success();
    }
}
