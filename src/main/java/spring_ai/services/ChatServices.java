package spring_ai.services;

import reactor.core.publisher.Flux;

import java.util.List;

public interface ChatServices {

public String chatTemplate(String query);

    Flux<String> stremChat(String query);

    void saveData(List<String> list);
}
