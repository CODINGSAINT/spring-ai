package com.codingsaint.ai;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class ContentFilterAdvisor implements CallAdvisor {
    private static final Logger log = LoggerFactory.getLogger(ContentFilterAdvisor.class);
    private static final Set<String> BLOCKED_TERMS = Set.of(
            "password dump", "credit card scrape"
    );



        @Override
        public int getOrder() { return Ordered.HIGHEST_PRECEDENCE; } // runs first

        @Override
        public ChatClientResponse adviseCall(ChatClientRequest request, CallAdvisorChain chain) {
            String text = request.prompt().getUserMessage().getText().toLowerCase();

            if (BLOCKED_TERMS.stream().anyMatch(text::contains)) {
                log.warn("Blocked request — prohibited content");
                throw new IllegalArgumentException("Prompt blocked by content policy"); // short-circuits
            }

            return chain.nextCall(request);
    }


    @Override
    public String getName() {
        return "contentFilterAdvisor";
    }
}
