package com.codingsaint.ai;

import org.springframework.ai.anthropic.AnthropicChatModel;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class AIConfig {

    @Bean
    public ChatClient openAiChatClient(OpenAiChatModel openAiChatModel,
                                       LoggingAdvisor loggingAdvisor ,
                                       ContentFilterAdvisor contentFilterAdvisor) {
        return ChatClient.builder(openAiChatModel)
                .defaultSystem("You are a creative writing assistant.")
                .defaultAdvisors(contentFilterAdvisor,loggingAdvisor)
                .build();
    }

    @Bean
    public ChatClient anthropicChatClient(AnthropicChatModel anthropicChatModel) {
        return ChatClient.builder(anthropicChatModel)
                .defaultSystem("You are a precise summarization engine.")
                .build();
    }

    @Bean
    public ChatClient groqChatClient(
            @Value("${spring.ai.openai-groq.api-key}") String apiKey,
            @Value("${spring.ai.openai-groq.base-url}") String baseUrl) {

        var openAiApi = new OpenAiApi.Builder().
                apiKey(apiKey)
                .baseUrl(baseUrl)
                .build();
        var chatOptions = OpenAiChatOptions.builder()
                .model("openai/gpt-oss-20b")
                .build();
        var chatModel =  OpenAiChatModel.builder()
                .openAiApi(openAiApi)
                .defaultOptions(chatOptions)
                .build();

        return ChatClient.builder(chatModel)
                .defaultSystem("You are a fast inference assistant.")
                .build();
    }


}
