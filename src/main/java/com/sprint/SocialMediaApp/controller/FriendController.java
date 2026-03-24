package com.sprint.SocialMediaApp.controller;

import com.sprint.SocialMediaApp.entity.Friend;
import com.sprint.SocialMediaApp.entity.User;
import com.sprint.SocialMediaApp.repository.FriendRepository;
import com.sprint.SocialMediaApp.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/friends")
public class FriendController {

    private final FriendRepository friendRepository;
    private final UserRepository userRepository;

    public FriendController(FriendRepository friendRepository, UserRepository userRepository) {
        this.friendRepository = friendRepository;
        this.userRepository = userRepository;
    }

    @PostMapping("/requests")
    public ResponseEntity<?> sendFriendRequest(@RequestBody FriendRequestBody request) {
        if (request.senderId() == null || request.receiverId() == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "senderId and receiverId are required"));
        }
        if (request.senderId().equals(request.receiverId())) {
            return ResponseEntity.badRequest().body(Map.of("message", "Cannot send friend request to self"));
        }

        Optional<User> sender = userRepository.findById(request.senderId());
        Optional<User> receiver = userRepository.findById(request.receiverId());

        if (sender.isEmpty() || receiver.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Sender or receiver not found"));
        }

        if (friendRepository.findByUser1UserIDAndUser2UserID(request.senderId(), request.receiverId()).isPresent()
                || friendRepository.findByUser2UserIDAndUser1UserID(request.senderId(), request.receiverId())
                        .isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", "Friend request already exists"));
        }

        Friend friendship = new Friend();
        friendship.setFriendshipID(nextFriendshipId());
        friendship.setUser1(sender.get());
        friendship.setUser2(receiver.get());
        friendship.setStatus(Friend.Status.pending);

        return ResponseEntity.status(HttpStatus.CREATED).body(friendRepository.save(friendship));
    }

    @GetMapping("/requests")
    public ResponseEntity<?> getFriendRequests(@RequestHeader(value = "X-USER-ID", required = false) Integer userId) {
        if (userId == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "X-USER-ID header is required"));
        }

        if (!userRepository.existsById(userId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "User not found"));
        }

        List<Friend> requests = friendRepository.findByUser2UserIDAndStatus(userId, Friend.Status.pending);
        return ResponseEntity.ok(requests);
    }

    @PutMapping("/{requestId}/accept")
    public ResponseEntity<?> acceptFriendRequest(@PathVariable Integer requestId) {
        Optional<Friend> optionalFriendRequest = friendRepository.findById(requestId);
        if (optionalFriendRequest.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Friend request not found"));
        }

        Friend friendRequest = optionalFriendRequest.get();
        friendRequest.setStatus(Friend.Status.accepted);
        return ResponseEntity.ok(friendRepository.save(friendRequest));
    }

    @DeleteMapping("/{requestId}")
    public ResponseEntity<?> deleteFriendRequest(@PathVariable Integer requestId) {
        if (!friendRepository.existsById(requestId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Friend request not found"));
        }

        friendRepository.deleteById(requestId);
        return ResponseEntity.ok(Map.of("message", "Friend request deleted"));
    }

    @GetMapping
    public ResponseEntity<?> getFriends(@RequestHeader(value = "X-USER-ID", required = false) Integer userId) {
        if (userId == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "X-USER-ID header is required"));
        }

        if (!userRepository.existsById(userId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "User not found"));
        }

        List<Friend> friendships = friendRepository.findByUser1UserIDOrUser2UserID(userId, userId);
        List<User> friends = new ArrayList<>();

        for (Friend friendship : friendships) {
            if (friendship.getStatus() != Friend.Status.accepted) {
                continue;
            }

            if (friendship.getUser1() != null && !friendship.getUser1().getUserID().equals(userId)) {
                friends.add(friendship.getUser1());
            }
            if (friendship.getUser2() != null && !friendship.getUser2().getUserID().equals(userId)) {
                friends.add(friendship.getUser2());
            }
        }

        return ResponseEntity.ok(friends);
    }

    private Integer nextFriendshipId() {
        return friendRepository.findTopByOrderByFriendshipIDDesc().map(friend -> friend.getFriendshipID() + 1)
                .orElse(1);
    }

    public record FriendRequestBody(Integer senderId, Integer receiverId) {
    }
}
