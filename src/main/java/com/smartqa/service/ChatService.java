package com.smartqa.service;

import com.smartqa.dto.ChatDTO;
import com.smartqa.entity.Message;
import com.smartqa.vo.ConversationVO;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

public interface ChatService {

    /**
     * Send message and get AI response (SSE stream)
     */
    SseEmitter streamChat(ChatDTO dto);

    /**
     * Get conversation list for current user
     */
    List<ConversationVO> listConversations();

    /**
     * Get message history for a conversation
     */
    List<Message> getMessages(Long conversationId);

    /**
     * Delete a conversation
     */
    void deleteConversation(Long conversationId);
}
