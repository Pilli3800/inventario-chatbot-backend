package com.pilli3800.inventario.data.dto.response.ia;

import com.pilli3800.inventario.data.models.chat.ChatMessage;
import com.pilli3800.inventario.data.models.chat.ChatSession;
import com.pilli3800.inventario.data.models.enums.ChatMessageRole;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ChatHistoryMessageResponseTest {

    @Test
    void debeMapearDesdeChatMessage() {
        ChatSession session = new ChatSession();
        session.setSessionId("session-1");

        ChatMessage message = new ChatMessage();
        message.setSession(session);
        message.setRole(ChatMessageRole.ASSISTANT);
        message.setContent("respuesta");

        ChatHistoryMessageResponse dto = ChatHistoryMessageResponse.from(message);

        assertEquals("assistant", dto.role());
        assertEquals("respuesta", dto.message());
    }
}
