package com.pilli3800.inventario.service;

import com.pilli3800.inventario.data.dto.response.ia.ChatHistoryMessageResponse;
import com.pilli3800.inventario.data.dto.response.ia.ChatHistoryResponse;
import com.pilli3800.inventario.data.models.chat.ChatMessage;
import com.pilli3800.inventario.data.models.chat.ChatSession;
import com.pilli3800.inventario.data.models.enums.ChatMessageRole;
import com.pilli3800.inventario.repository.ChatMessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatMemoryService {

    private final ChatMessageRepository chatMessageRepository;

    @Value("${inventario.chat.max-history-chars:8000}")
    private int maxHistoryChars = 8000;

    public List<ChatMessage> getRecentMessages(ChatSession session) {
        List<ChatMessage> messages = new java.util.ArrayList<>();
        int chars = 0;

        for (ChatMessage message : chatMessageRepository.findTop20BySessionOrderByIdDesc(session)) {
            int messageChars = message.getContent() == null ? 0 : message.getContent().length();
            if (!messages.isEmpty() && chars + messageChars > maxHistoryChars) {
                break;
            }
            messages.add(message);
            chars += messageChars;
            if (messages.size() == 4) {
                break;
            }
        }

        Collections.reverse(messages);
        return messages;
    }

    public ChatHistoryResponse getHistory(ChatSession session) {
        List<ChatHistoryMessageResponse> messages = chatMessageRepository.findBySessionOrderByIdAsc(session)
                .stream()
                .map(ChatHistoryMessageResponse::from)
                .toList();

        return new ChatHistoryResponse(session.getSessionId(), messages);
    }

    public void saveInteraction(ChatSession session, String userMessage, String assistantMessage) {
        ChatMessage user = new ChatMessage();
        user.setSession(session);
        user.setRole(ChatMessageRole.USER);
        user.setContent(userMessage);
        chatMessageRepository.save(user);

        ChatMessage assistant = new ChatMessage();
        assistant.setSession(session);
        assistant.setRole(ChatMessageRole.ASSISTANT);
        assistant.setContent(assistantMessage);
        chatMessageRepository.save(assistant);
    }
}
