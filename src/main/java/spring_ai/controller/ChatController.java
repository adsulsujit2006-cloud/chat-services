
package spring_ai.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import reactor.core.publisher.Flux;
import spring_ai.services.ChatServices;

@RestController
@RequestMapping("/ai")
public class ChatController {

    private final ChatServices chatServices;

    // Constructor injection
    public ChatController(ChatServices chatServices) {
        this.chatServices = chatServices;
    }

    @GetMapping("/chat")
    public ResponseEntity<String> chat(
            @RequestParam("q") String message) {

        String responseContent = chatServices.chatTemplate(message);

        return ResponseEntity.ok(responseContent);
    }

    @GetMapping("/strem-chat")
    public ResponseEntity<Flux<String>> dtremChat(@RequestParam("q") String query){
        return ResponseEntity.ok(chatServices.stremChat(query));
    }
}
