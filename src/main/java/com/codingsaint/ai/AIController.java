package com.codingsaint.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import reactor.core.publisher.Flux;


@RestController
public class AIController {

    public final ChatClient chatClient;
    
    public AIController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping("/ai")
    public String askQuestion(@RequestParam String question) {
        return this.chatClient.prompt()
        .user(question)
        .call()
        .content();
    }
    @GetMapping("/ai/metadata")
    public String askQuestionMetadata(@RequestParam String question) {
        ChatResponse response = chatClient.prompt()
        .user(question)
        .call()
        .chatResponse();

        Generation generation = response.getResult();
        String finishReason = generation.getMetadata().getFinishReason();
        int tokenCount = response.getMetadata().getUsage().getTotalTokens();
        return finishReason;
    }

    @GetMapping(value = "/ai/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> askQuestionStream(@RequestParam String question) {
        return this.chatClient.prompt()
        .user(question)
        .stream().content();
    }
    record Movie(String title, String director, int year) {}
    @GetMapping(value = "/ai/movies")
    public Movie askQuestionMovies(@RequestParam String question) {
        return this.chatClient.prompt()
        .user(question)
        .call().entity(Movie.class);
    }


}
