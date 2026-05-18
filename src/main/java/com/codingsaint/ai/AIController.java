package com.codingsaint.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import reactor.core.publisher.Flux;


@RestController
public class AIController {

    public final ChatClient openAiClient;
    public final ChatClient antthropicClient;

    public final ModelRouter modelRouter;

    private final LoggingAdvisor loggingAdvisor;
    private final ContentFilterAdvisor contentFilterAdvisor;

    private final StreamLoggingAdvisor streamLoggingAdvisor;

    public AIController(@Qualifier("openAiChatClient") ChatClient openAiClient,
                        @Qualifier ("anthropicChatClient") ChatClient antthropicClient, ModelRouter modelRouter, LoggingAdvisor loggingAdvisor, ContentFilterAdvisor contentFilterAdvisor, StreamLoggingAdvisor streamLoggingAdvisor) {
        this.openAiClient = openAiClient;
        this.antthropicClient = antthropicClient;
        this.modelRouter = modelRouter;
        this.loggingAdvisor = loggingAdvisor;
        this.contentFilterAdvisor = contentFilterAdvisor;
        this.streamLoggingAdvisor = streamLoggingAdvisor;
    }

    @GetMapping("/summarize")
    public String summarize(@RequestParam String text) {
        return this.antthropicClient .prompt()
        .user(text)
        .call()
        .content();
    }

    @GetMapping("/fast-answer")
    public String fastAnswer(@RequestParam String question) {
        return this.modelRouter.route("fast")
        .prompt()
        .user(question)
        .call()
        .content();
    }
    @GetMapping("/ai")
    public String askQuestion(@RequestParam String question) {
        return this.openAiClient.prompt()
        .user(question)
        .call()
        .content();
    }
    @GetMapping("/ai/metadata")
    public String askQuestionMetadata(@RequestParam String question) {
        ChatResponse response = openAiClient.prompt()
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
        return this.openAiClient
        .mutate().defaultAdvisors(streamLoggingAdvisor).build().
                prompt()
        .user(question)
        .stream().content();
    }
    record Movie(String title, String director, int year) {}
    @GetMapping(value = "/ai/movies")
    public Movie askQuestionMovies(@RequestParam String question) {
        return this.openAiClient.prompt()
        .user(question)
        .call().entity(Movie.class);
    }

    @GetMapping(value = "/ai/movies/mutate/example")
    public Movie askQuestionMoviesMutateExample(@RequestParam String question) {
        return this.openAiClient.mutate()
                .defaultSystem(
                        """
                                You are a movie database assistant. You will be given a question about movies
                                , and you should respond with a JSON object containing the title, director, 
                                and year of the movie that best answers the question
                                 """).
                defaultAdvisors(contentFilterAdvisor, loggingAdvisor).
                build().

                prompt()
                .user(question)
                .call().entity(Movie.class);
    }


}
