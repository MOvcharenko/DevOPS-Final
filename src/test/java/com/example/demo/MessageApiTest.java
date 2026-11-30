package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@AutoConfigureTestRestTemplate
class MessageApiTest {

  @Autowired TestRestTemplate rest;

  @Test
  void postThenReadInbox() {
    var msg = new Message("alice", "bob", "handover: ticket 4471 escalated");

    ResponseEntity<String> post = rest.postForEntity("/api/messages", msg, String.class);
    assertThat(post.getStatusCode()).isEqualTo(HttpStatus.CREATED);

    ResponseEntity<String> inbox = rest.getForEntity("/api/messages/bob", String.class);
    assertThat(inbox.getBody()).contains("ticket 4471");
  }
}
