package com.codingsaint.ai;

import io.modelcontextprotocol.client.McpSyncClient;
import org.jspecify.annotations.Nullable;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.mcp.AsyncMcpToolCallbackProvider;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;


@RestController
public class AIController {

    public final ChatClient openAiClient;
    public final ChatClient antthropicClient;

    public final ModelRouter modelRouter;

    private final LoggingAdvisor loggingAdvisor;
    private final ContentFilterAdvisor contentFilterAdvisor;

    private final StreamLoggingAdvisor streamLoggingAdvisor;
    // New additions for RAG and MCP segments
    private final SimpleVectorStore vectorStore;
    private final List<McpSyncClient> mcpClients;

    // Inject the auto-configured Provider bean instead of raw clients
    private final AsyncMcpToolCallbackProvider mcpToolCallbackProvider;
    public AIController(@Qualifier("openAiChatClient") ChatClient openAiClient,
                        @Qualifier ("anthropicChatClient") ChatClient antthropicClient, ModelRouter modelRouter, LoggingAdvisor loggingAdvisor, ContentFilterAdvisor contentFilterAdvisor, StreamLoggingAdvisor streamLoggingAdvisor, SimpleVectorStore vectorStore, List<McpSyncClient> mcpClients, AsyncMcpToolCallbackProvider mcpToolCallbackProvider) {
        this.openAiClient = openAiClient;
        this.antthropicClient = antthropicClient;
        this.modelRouter = modelRouter;
        this.loggingAdvisor = loggingAdvisor;
        this.contentFilterAdvisor = contentFilterAdvisor;
        this.streamLoggingAdvisor = streamLoggingAdvisor;
        this.vectorStore = vectorStore;
        this.mcpClients = mcpClients;
        this.mcpToolCallbackProvider = mcpToolCallbackProvider;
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

    @GetMapping(value = "/ai/shipment/track")
    public String trackShipment(@RequestParam String trackingNumber) {
        return this.openAiClient.mutate()
                .defaultSystem(
                        """
                                You are a helpful assistant for tracking shipments. When given a tracking number, 
                                you will respond with the current status of the shipment.
                                 """).
                defaultAdvisors(contentFilterAdvisor, loggingAdvisor).
                build().
                prompt()
                .user("Track shipment with tracking number: " + trackingNumber)
                .tools(new ShipmentTools())
                .call().content();
    }

    @PostMapping   (value = "/ai/cart/add", produces = MediaType.APPLICATION_JSON_VALUE)
    public CartConfirmation addToCart(@RequestParam String productId, @RequestParam int quantity) {
        return this.openAiClient.mutate()
                .defaultSystem(
                        """
                                You are a helpful assistant for managing a shopping cart. When given a product ID and quantity, 
                                you will respond with a confirmation that the product has been added to the cart.
                                 """).
                defaultAdvisors(contentFilterAdvisor, loggingAdvisor).
                build().
                prompt()
                .user("Add to cart: Product ID " + productId + ", Quantity " + quantity)
                .tools(new ShipmentTools())
                .call().entity(CartConfirmation.class);
    }

    @GetMapping("/ai/orders")
    public @Nullable String getOrders(@RequestParam String userId) {
        return this.openAiClient.mutate()
                .defaultSystem(
                        """
                                You are a helpful assistant for retrieving a user's order history. When given a user ID, 
                                you will respond with a list of the user's past orders, including order ID, product names, and order dates.
                                 """).
                defaultAdvisors(contentFilterAdvisor, loggingAdvisor).
                build().
                prompt()
                .user("Get order history for user ID: " + userId)
                .tools(new ShipmentTools())
                .toolContext(Map.of("userId", userId))
                .call().content();
    }

    String jobPostingText = """
    Hey team, we urgently need to hire a Senior Java Engineer for our main office 
    over in Austin, TX. This is a full-time role at Acme Corp. We are looking for 
    someone who has at least 5 years of experience with Spring Boot and can design 
    clean microservice architectures. They must be comfortable working with SQL 
    databases like PostgreSQL, and knowing AWS cloud deployment is a huge plus. 
    The hiring manager approved a salary bracket between $130,000 and $160,000 
    annually depending on the interview performance. Let's get this posted!
    """;
    @GetMapping("/ai/extract-job")
    public JobPosting askJOobPostingQuestion() {
        return this.openAiClient.prompt()
                .user(u->u.text("Extract the job Posting from the  listing -> {text}").param("text",jobPostingText))
                .call()
                // Replaces .content() with .entity() to map directly to your record schema
                .entity(JobPosting.class);
    }

    // ==========================================
    // DEMO ENDPOINT RAG: Simple RAG via Advisor
    // ==========================================
    @GetMapping("/ai/rag/ask")
    public String askWithContext(@RequestParam String question) {
        return this.openAiClient.mutate()
                //
                .defaultAdvisors(QuestionAnswerAdvisor.builder(this.vectorStore)
                        .searchRequest(SearchRequest.builder().topK(2).build())
                        .build())
                .build()
                .prompt()
                .user(question)
                .call()
                .content();
    }

    // ==========================================
    // DEMO ENDPOINT MCP: Model Context Protocol (MCP)
    // ==========================================
    @GetMapping("/ai/mcp/execute")
    public String askMcpServer(@RequestParam String prompt) {
        // Collect all exposed tools across any active MCP servers
        return this.openAiClient.mutate()
                .build()
                .prompt()
                .user(prompt)
                // Injected provider handles mapping the server definitions automatically
                .toolCallbacks(this.mcpToolCallbackProvider.getToolCallbacks())
                .call()
                .content();
    }


}
