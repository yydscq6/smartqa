package com.smartqa.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartqa.common.BusinessException;
import com.smartqa.common.ErrorCode;
import com.smartqa.config.SmartQaProperties;
import com.smartqa.dto.ChatDTO;
import com.smartqa.entity.Conversation;
import com.smartqa.mapper.ConversationMapper;
import com.smartqa.mapper.MessageMapper;
import com.smartqa.service.ChatService;
import com.smartqa.vo.ConversationVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private final ConversationMapper conversationMapper;
    private final MessageMapper messageMapper;
    private final ChatClient chatClient;
    private final SmartQaProperties smartQaProperties;

    @Override
    public SseEmitter streamChat(ChatDTO dto) {
        long userId = StpUtil.getLoginIdAsLong();
        SseEmitter emitter = new SseEmitter(120000L);

        CompletableFuture.runAsync(() -> {
            try {
                // 1. Get or create conversation
                Conversation conversation = getOrCreateConversation(dto, userId);

                // 2. Save user message to DB
                com.smartqa.entity.Message userMsg = new com.smartqa.entity.Message();
                userMsg.setConversationId(conversation.getId());
                userMsg.setRole("user");
                userMsg.setContent(dto.getMessage());
                userMsg.setTokenCount(0);
                messageMapper.insert(userMsg);

                // 3. Load conversation history for context
                List<com.smartqa.entity.Message> history = loadHistory(conversation.getId());

                // 4. Build messages with history for multi-turn context
                List<org.springframework.ai.chat.messages.Message> chatMessages = new ArrayList<>();
                chatMessages.add(new SystemMessage(smartQaProperties.getSystemPrompt()));
                for (com.smartqa.entity.Message msg : history) {
                    switch (msg.getRole()) {
                        case "user" -> chatMessages.add(new UserMessage(msg.getContent()));
                        case "assistant" -> chatMessages.add(new AssistantMessage(msg.getContent()));
                        default -> {} // skip system messages from DB
                    }
                }

                // 5. Call AI with streaming (using history context)
                StringBuilder fullResponse = new StringBuilder();

                try {
                    chatClient.prompt()
                            .messages(chatMessages)
                            .stream()
                            .chatResponse()
                            .toStream()
                            .forEach(chunk -> {
                                String content = chunk.getResult().getOutput().getText();
                                if (content != null && !content.isEmpty()) {
                                    fullResponse.append(content);
                                    try {
                                        emitter.send(SseEmitter.event()
                                                .name("message")
                                                .data(content));
                                    } catch (IOException e) {
                                        log.warn("SSE send failed: {}", e.getMessage());
                                    }
                                }
                            });
                } catch (Exception streamEx) {
                    log.warn("Streaming failed, trying non-streaming mode: {}", streamEx.getMessage());
                    // Fallback: try non-streaming mode
                    String response = chatClient.prompt()
                            .messages(chatMessages)
                            .call()
                            .content();
                    if (response != null && !response.isEmpty()) {
                        fullResponse.append(response);
                        emitter.send(SseEmitter.event()
                                .name("message")
                                .data(response));
                    } else {
                        throw new BusinessException(ErrorCode.AI_SERVICE_ERROR,
                                "AI returned empty response. Please check model configuration.");
                    }
                }

                // 6. Save AI response
                if (fullResponse.length() > 0) {
                    com.smartqa.entity.Message assistantMsg = new com.smartqa.entity.Message();
                    assistantMsg.setConversationId(conversation.getId());
                    assistantMsg.setRole("assistant");
                    assistantMsg.setContent(fullResponse.toString());
                    assistantMsg.setTokenCount(0);
                    messageMapper.insert(assistantMsg);
                }

                // 7. Update title if new conversation
                if (conversation.getTitle() == null || conversation.getTitle().equals("新对话")) {
                    String title = dto.getMessage().length() > 30
                            ? dto.getMessage().substring(0, 30) + "..."
                            : dto.getMessage();
                    conversation.setTitle(title);
                    conversationMapper.updateById(conversation);
                }

                // 8. Send done
                emitter.send(SseEmitter.event().name("done").data("[DONE]"));
                emitter.complete();

            } catch (BusinessException e) {
                log.error("Business error in chat: {}", e.getMessage());
                sendErrorAndComplete(emitter, e.getCode(), e.getMessage());
            } catch (Exception e) {
                log.error("Chat error: ", e);
                sendErrorAndComplete(emitter, 500, "AI service error: " + e.getMessage());
            }
        });

        emitter.onTimeout(() -> {
            log.warn("SSE timeout for user {}", userId);
            emitter.complete();
        });
        emitter.onError(e -> log.warn("SSE error: {}", e.getMessage()));

        return emitter;
    }

    /**
     * Load recent message history for conversation context
     */
    private List<com.smartqa.entity.Message> loadHistory(Long conversationId) {
        int maxHistory = smartQaProperties.getMaxHistoryMessages();
        List<com.smartqa.entity.Message> allMessages = messageMapper.selectList(
                new LambdaQueryWrapper<com.smartqa.entity.Message>()
                        .eq(com.smartqa.entity.Message::getConversationId, conversationId)
                        .orderByAsc(com.smartqa.entity.Message::getCreatedAt));

        // Keep only the last N messages for context window
        if (allMessages.size() > maxHistory) {
            return allMessages.subList(allMessages.size() - maxHistory, allMessages.size());
        }
        return allMessages;
    }

    private void sendErrorAndComplete(SseEmitter emitter, int code, String message) {
        try {
            emitter.send(SseEmitter.event()
                    .name("error")
                    .data("{\"code\":" + code + ",\"message\":\"" + escapeJson(message) + "\"}"));
        } catch (IOException ex) {
            log.warn("Failed to send error event: {}", ex.getMessage());
        }
        emitter.complete();
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private Conversation getOrCreateConversation(ChatDTO dto, Long userId) {
        if (dto.getConversationId() != null) {
            Conversation conv = conversationMapper.selectById(dto.getConversationId());
            if (conv == null || !conv.getUserId().equals(userId)) {
                throw new BusinessException(ErrorCode.CONVERSATION_NOT_FOUND);
            }
            return conv;
        }
        Conversation conv = new Conversation();
        conv.setUserId(userId);
        conv.setTitle("新对话");
        conv.setModelName(dto.getModel() != null ? dto.getModel() : "MiMo-v2.5-pro");
        conversationMapper.insert(conv);
        return conv;
    }

    @Override
    public List<ConversationVO> listConversations() {
        long userId = StpUtil.getLoginIdAsLong();
        List<Conversation> conversations = conversationMapper.selectList(
                new LambdaQueryWrapper<Conversation>()
                        .eq(Conversation::getUserId, userId)
                        .orderByDesc(Conversation::getUpdatedAt));

        List<ConversationVO> voList = new ArrayList<>();
        for (Conversation conv : conversations) {
            ConversationVO vo = new ConversationVO();
            vo.setId(conv.getId());
            vo.setTitle(conv.getTitle());
            vo.setModelName(conv.getModelName());
            vo.setCreatedAt(conv.getCreatedAt());
            vo.setUpdatedAt(conv.getUpdatedAt());
            voList.add(vo);
        }
        return voList;
    }

    @Override
    public List<com.smartqa.entity.Message> getMessages(Long conversationId) {
        return messageMapper.selectList(
                new LambdaQueryWrapper<com.smartqa.entity.Message>()
                        .eq(com.smartqa.entity.Message::getConversationId, conversationId)
                        .orderByAsc(com.smartqa.entity.Message::getCreatedAt));
    }

    @Override
    public void deleteConversation(Long conversationId) {
        long userId = StpUtil.getLoginIdAsLong();
        Conversation conv = conversationMapper.selectById(conversationId);
        if (conv == null || !conv.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.CONVERSATION_NOT_FOUND);
        }
        conversationMapper.deleteById(conversationId);
        messageMapper.delete(
                new LambdaQueryWrapper<com.smartqa.entity.Message>().eq(com.smartqa.entity.Message::getConversationId, conversationId));
    }
}
