package com.example.demo;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final MessageRepository repository;

    public MessageController(MessageRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    public ResponseEntity<Message> sendMessage(@RequestBody Message message) {
        return ResponseEntity.status(201).body(repository.save(message));
    }

    @GetMapping("/{recipient}")
    public List<Message> getInbox(@PathVariable String recipient) {
        return repository.findByRecipientIgnoreCaseOrderByCreatedAtDesc(recipient);
    }
}