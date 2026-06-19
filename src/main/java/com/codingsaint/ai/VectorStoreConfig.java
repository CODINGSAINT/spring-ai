package com.codingsaint.ai;


import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.List;

@Configuration
public class VectorStoreConfig {

    @Bean
    public SimpleVectorStore vectorStore(EmbeddingModel embeddingModel) {
        return  SimpleVectorStore.builder(embeddingModel).build();
    }

    @Bean
    public CommandLineRunner loadTestData(SimpleVectorStore vectorStore) {
        return args -> {
            // Simulated private knowledge file content
            vectorStore.accept(List.of(
                    new Document("Project Alpha's release date is set for December 15, 2026. The lead architect is John Doe."),
                    new Document("Project Alpha's budget is $1.2M and it targets internal cloud infrastructure optimization.")
            ));
            System.out.println(">>> Demo Knowledge Base Loaded into Memory! <<<");
        };
    }
}
