package spring_ai.util;

import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.ai.chat.client.ChatClient;


@Configuration
public class AiConfig {

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder) {
        return builder
                .defaultAdvisors(new SimpleLoggerAdvisor())
                .defaultSystem("You are a helpful coding assistant. You are an expert in coding.")
                .defaultOptions(
                        OllamaChatOptions.builder()
                                .model("llama3.2")
                                .temperature(0.3)
//                                .numPredict(200)

                                .build()
                )
                .build();
    }
}