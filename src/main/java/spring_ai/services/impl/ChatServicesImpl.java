
package spring_ai.services.impl;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;

import reactor.core.publisher.Flux;
import spring_ai.services.ChatServices;

@Service
public class ChatServicesImpl implements ChatServices {

    private final ChatClient chatClient;

    private final VectorStore vectorStore;

    @Value("classpath:prompt/system-message.st")
    private Resource systemMessage;

    @Value("classpath:prompt/user-Message.st")
    private Resource userMessage;

    public ChatServicesImpl(
            ChatClient.Builder builder,
            VectorStore vectorStore) {

        this.chatClient = builder.build();
        this.vectorStore = vectorStore;
    }

    // Read Resource File
    private String readPrompt(Resource resource) throws IOException {

        return StreamUtils.copyToString(
                resource.getInputStream(),
                StandardCharsets.UTF_8
        );
    }

    // Normal Chat Response
    @Override
    public String chatTemplate(String query) {

        try {

            if (query == null || query.isBlank()) {
                throw new IllegalArgumentException(
                        "Coding concept cannot be empty"
                );
            }

            // Read system prompt
            String systemPrompt = readPrompt(systemMessage);

            // Read user prompt template
            String userPrompt = readPrompt(userMessage);

            // Validate placeholder
            if (!userPrompt.contains("{concept}")) {
                throw new IllegalStateException(
                        "Missing {concept} placeholder in user-Message.st"
                );
            }

            // Replace template variable
            String finalUserPrompt =
                    userPrompt.replace("{concept}", query);

            // Generate AI response
            String response = chatClient
                    .prompt()
                    .advisors(new SimpleLoggerAdvisor())
                    .system(systemPrompt)
                    .user(finalUserPrompt)
                    .call()
                    .content();

            return response;

        } catch (IOException e) {

            throw new RuntimeException(
                    "Unable to read prompt template files", e
            );
        }
    }

    // Streaming Chat Response
    @Override
    public Flux<String> stremChat(String query) {

        if (query == null || query.isBlank()) {
            return Flux.error(
                    new IllegalArgumentException(
                            "Coding concept cannot be empty"
                    )
            );
        }

        try {

            // Read prompt files
            String systemPrompt = readPrompt(systemMessage);
            String userPrompt = readPrompt(userMessage);

            if (!userPrompt.contains("{concept}")) {
                throw new IllegalStateException(
                        "Missing {concept} placeholder in user-Message.st"
                );
            }

            String finalUserPrompt =
                    userPrompt.replace("{concept}", query);

            // Generate streaming response
            return chatClient
                    .prompt()
                    .system(systemPrompt)
                    .user(finalUserPrompt)
                    .stream()
                    .content();

        } catch (IOException e) {

            return Flux.error(
                    new RuntimeException(
                            "Unable to read prompt template files", e
                    )
            );
        }
    }

    // Save Data into Vector Database
    @Override
    public void saveData(List<String> list) {



        // Convert String into Spring AI Documents
        List<Document> documentList = list.stream()
                .map(Document::new).toList();
        // Save documents into VectorStore
        this.vectorStore.add(documentList);
    }
}
