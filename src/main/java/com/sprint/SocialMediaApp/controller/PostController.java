package com.sprint.SocialMediaApp.controller;

import com.sprint.SocialMediaApp.entity.Friend;
import com.sprint.SocialMediaApp.entity.Post;
import com.sprint.SocialMediaApp.entity.User;
import com.sprint.SocialMediaApp.repository.FriendRepository;
import com.sprint.SocialMediaApp.repository.PostRepository;
import com.sprint.SocialMediaApp.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api")
public class PostController {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final FriendRepository friendRepository;

    public PostController(PostRepository postRepository, UserRepository userRepository,
            FriendRepository friendRepository) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.friendRepository = friendRepository;
    }

    @PostMapping("/posts")
    public ResponseEntity<?> createPost(@RequestBody CreatePostRequest request) {
        if (request.userId() == null || request.content() == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "userId and content are required"));
        }

        Optional<User> user = userRepository.findById(request.userId());
        if (user.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "User not found"));
        }

        Post post = new Post();
        post.setPostID(nextPostId());
        post.setContent(request.content());
        post.setTimestamp(Timestamp.from(Instant.now()));
        post.setUser(user.get());

        return ResponseEntity.status(HttpStatus.CREATED).body(postRepository.save(post));
    }

    @GetMapping("/posts")
    public List<Post> getAllPosts() {
        return postRepository.findAll();
    }

    @GetMapping("/posts/{postId}")
    public ResponseEntity<?> getPostById(@PathVariable Integer postId) {
        return postRepository.findById(postId)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Post not found")));
    }

    @PutMapping("/posts/{postId}")
    public ResponseEntity<?> updatePost(@PathVariable Integer postId, @RequestBody UpdatePostRequest request) {
        Optional<Post> optionalPost = postRepository.findById(postId);
        if (optionalPost.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Post not found"));
        }

        Post post = optionalPost.get();
        if (request.content() != null) {
            post.setContent(request.content());
        }
        return ResponseEntity.ok(postRepository.save(post));
    }

    @DeleteMapping("/posts/{postId}")
    public ResponseEntity<?> deletePost(@PathVariable Integer postId) {
        if (!postRepository.existsById(postId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Post not found"));
        }

        postRepository.deleteById(postId);
        return ResponseEntity.ok(Map.of("message", "Post deleted"));
    }

    @GetMapping("/feed")
    public ResponseEntity<?> getFeed(@RequestHeader(value = "X-USER-ID", required = false) Integer userId) {
        if (userId == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "X-USER-ID header is required"));
        }
        if (!userRepository.existsById(userId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "User not found"));
        }

        List<Friend> friendships = friendRepository.findByUser1UserIDOrUser2UserID(userId, userId);
        Set<Integer> userIds = new HashSet<>();
        userIds.add(userId);

        for (Friend friendship : friendships) {
            if (friendship.getStatus() != Friend.Status.accepted) {
                continue;
            }
            if (friendship.getUser1() != null) {
                userIds.add(friendship.getUser1().getUserID());
            }
            if (friendship.getUser2() != null) {
                userIds.add(friendship.getUser2().getUserID());
            }
        }

        List<Post> feed = postRepository.findByUserUserIDInOrderByTimestampDesc(new ArrayList<>(userIds));
        return ResponseEntity.ok(feed);
    }

    private Integer nextPostId() {
        return postRepository.findTopByOrderByPostIDDesc().map(p -> p.getPostID() + 1).orElse(1);
    }

    public record CreatePostRequest(Integer userId, String content) {
    }

    public record UpdatePostRequest(String content) {
    }
}
