package com.pilli3800.inventario.config;

import com.pilli3800.inventario.service.ChatPromptService;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class ChatClientConfig {

    @Bean
    @Primary
    public ChatClient chatClient(@Qualifier("groqChatClient") ChatClient groqChatClient) {
        return groqChatClient;
    }

    @Bean("groqChatClient")
    public ChatClient groqChatClient(OpenAiChatModel chatModel, ChatPromptService chatPromptService) {
        return ChatClient.builder(chatModel)
                .defaultSystem(chatPromptService.obtenerPromptBase())
                .build();
    }

    @Bean("geminiChatClient")
    public ChatClient geminiChatClient(GoogleGenAiChatModel chatModel, ChatPromptService chatPromptService) {
        return ChatClient.builder(chatModel)
                .defaultSystem(chatPromptService.obtenerPromptBase())
                .build();
    }

    @Bean("classifierChatClient")
    public ChatClient classifierChatClient(@Qualifier("groqChatClient") ChatClient groqChatClient) {
        return groqChatClient;
    }
}
