package com.example.demo;

import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    // This acts as primitive "database"
    private final List<Message> messageDatabase = new CopyOnWriteArrayList<>();

    // 1. Endpoint to RECEIVE data (POST)
    @PostMapping
    public String sendMessage(@RequestBody Message message) {
        messageDatabase.add(message);
        return "Message from " + message.sender() + " successfully delivered to " + message.recipient() + "!";
    }

    // 2. Endpoint to SEND data back (GET)
    @GetMapping("/{recipient}")
    public List<Message> getInbox(@PathVariable String recipient) {
        // Filter the database to only show messages for this specific recipient
        return messageDatabase.stream()
                .filter(m -> m.recipient().equalsIgnoreCase(recipient))
                .collect(Collectors.toList());
    }
}