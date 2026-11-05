/**
 * [Author] Maksym Ovcharenko
 * Course: SDT 213: Introduction to Software Engineering FA26
 * Due Date: November 17, 2026, 11:59 PM
 * Time Spent: 2~ hour
 * Description: Make an application using REST
 */

package com.example.demo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestClient;

import java.util.Scanner;

@SpringBootApplication
public class DemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }

    @Bean
    public CommandLineRunner runInteractiveClient() {
        return args -> {
            // Wait a second to let the server fully start up
            Thread.sleep(1000); 

            RestClient restClient = RestClient.create();
            String baseUrl = "http://localhost:8080/api/messages";
            try (Scanner scanner = new Scanner(System.in)) {

            System.out.println("\n=============================================");
            System.out.println("   WELCOME TO THE PRIMITIVE MESSAGING CLI");
            System.out.println("=============================================");

            boolean running = true;
            while (running) {
                System.out.println("\nWhat would you like to do?");
                System.out.println("1. Send a message");
                System.out.println("2. View an inbox");
                System.out.println("3. Exit");
                System.out.print("Enter choice (1-3): ");
                
                String choice = scanner.nextLine();

                switch (choice) {
                    case "1":
                        System.out.print("Enter your name (Sender): ");
                        String sender = scanner.nextLine();
                        System.out.print("Enter recipient's name: ");
                        String recipient = scanner.nextLine();
                        System.out.print("Enter message content: ");
                        String content = scanner.nextLine();

                        Message newMessage = new Message(sender, recipient, content);
                        
                        try {
                            String response = restClient.post()
                                    .uri(baseUrl)
                                    .body(newMessage)
                                    .retrieve()
                                    .body(String.class);
                            System.out.println("✅ SERVER RESPONSE: " + response);
                        } catch (Exception e) {
                            System.out.println("❌ Error sending message: " + e.getMessage());
                        }
                        break;

                    case "2":
                        System.out.print("Whose inbox do you want to view? ");
                        String inboxOwner = scanner.nextLine();

                        try {
                            Message[] inbox = restClient.get()
                                    .uri(baseUrl + "/" + inboxOwner)
                                    .retrieve()
                                    .body(Message[].class);

                            System.out.println("\n--- Inbox for " + inboxOwner + " ---");
                            if (inbox == null || inbox.length == 0) {
                                System.out.println("(No messages found)");
                            } else {
                                for (Message m : inbox) {
                                    System.out.println("From " + m.sender() + ": " + m.content());
                                }
                            }
                            System.out.println("-------------------------");
                        } catch (Exception e) {
                            System.out.println("❌ Error retrieving messages: " + e.getMessage());
                        }
                        break;

                    case "3":
                        System.out.println("Goodbye!");
                        running = false;
                        System.exit(0); // Shuts down app
                        break;

                    default:
                        System.out.println("Invalid choice. Please enter 1, 2, or 3.");
                }
            }
            }
        };
    }
}