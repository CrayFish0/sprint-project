package com.sprint.SocialMediaApp.controller;

import com.sprint.SocialMediaApp.entity.Message;
import com.sprint.SocialMediaApp.entity.User;
import com.sprint.SocialMediaApp.repository.MessageRepository;
import com.sprint.SocialMediaApp.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api")
public class MessageController {

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;

    public MessageController(MessageRepository messageRepository, UserRepository userRepository) {
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
    }

    @PostMapping("/messages")
    public ResponseEntity<?> createMessage(@RequestBody CreateMessageRequest request) {
        if (request.senderId() == null || request.receiverId() == null || request.messageText() == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "senderId, receiverId and messageText are required"));
        }

        Optional<User> sender = userRepository.findById(request.senderId());
        Optional<User> receiver = userRepository.findById(request.receiverId());

        if (sender.isEmpty() || receiver.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Sender or receiver not found"));
        }

        Message message = new Message();
        message.setMessageID(nextMessageId());
        message.setMessage_text(request.messageText());
        message.setTimestamp(Timestamp.from(Instant.now()));
        message.setSender(sender.get());
        message.setReceiver(receiver.get());

        return ResponseEntity.status(HttpStatus.CREATED).body(messageRepository.save(message));
    }

    @GetMapping("/messages/{messageId}")
    public ResponseEntity<?> getMessageById(@PathVariable Integer messageId) {
        return messageRepository.findById(messageId)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(
                        () -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Message not found")));
    }

    @GetMapping("/messages")
    public ResponseEntity<?> getMessagesBetweenUsers(@RequestParam Integer senderId, @RequestParam Integer receiverId) {
        List<Message> forward = messageRepository.findBySenderUserIDAndReceiverUserIDOrderByTimestampAsc(senderId,
                receiverId);
        List<Message> backward = messageRepository.findBySenderUserIDAndReceiverUserIDOrderByTimestampAsc(receiverId,
                senderId);

        List<Message> merged = new ArrayList<>();
        merged.addAll(forward);
        merged.addAll(backward);
        merged.sort(Comparator.comparing(Message::getTimestamp));

        return ResponseEntity.ok(merged);
    }

    @GetMapping("/conversations")
    public ResponseEntity<?> getConversations(@RequestHeader(value = "X-USER-ID", required = false) Integer userId) {
        if (userId == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "X-USER-ID header is required"));
        }
        if (!userRepository.existsById(userId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "User not found"));
        }

        List<Message> messages = messageRepository.findBySenderUserIDOrReceiverUserIDOrderByTimestampDesc(userId,
                userId);
        Map<Integer, ConversationSummary> summaries = new LinkedHashMap<>();

        for (Message message : messages) {
            Integer otherUserId = message.getSender().getUserID().equals(userId)
                    ? message.getReceiver().getUserID()
                    : message.getSender().getUserID();

            if (!summaries.containsKey(otherUserId)) {
                summaries.put(otherUserId, new ConversationSummary(
                        otherUserId,
                        message.getMessage_text(),
                        message.getTimestamp()));
            }
        }

        return ResponseEntity.ok(summaries.values());
    }

    private Integer nextMessageId() {
        return messageRepository.findTopByOrderByMessageIDDesc().map(message -> message.getMessageID() + 1).orElse(1);
    }

    public record CreateMessageRequest(Integer senderId, Integer receiverId, String messageText) {
    }

    public record ConversationSummary(Integer otherUserId, String lastMessage, Timestamp timestamp) {
    }
}
