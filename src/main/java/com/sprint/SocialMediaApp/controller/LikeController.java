package com.sprint.SocialMediaApp.controller;

import com.sprint.SocialMediaApp.entity.Like;
import com.sprint.SocialMediaApp.entity.Post;
import com.sprint.SocialMediaApp.entity.User;
import com.sprint.SocialMediaApp.repository.LikeRepository;
import com.sprint.SocialMediaApp.repository.PostRepository;
import com.sprint.SocialMediaApp.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class LikeController {

    private final LikeRepository likeRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;

    public LikeController(LikeRepository likeRepository, PostRepository postRepository, UserRepository userRepository) {
        this.likeRepository = likeRepository;
        this.postRepository = postRepository;
        this.userRepository = userRepository;
    }

    @PostMapping("/posts/{postId}/likes")
    public ResponseEntity<?> addLike(@PathVariable Integer postId, @RequestParam Integer userId) {
        Optional<Post> post = postRepository.findById(postId);
        if (post.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Post not found"));
        }

        Optional<User> user = userRepository.findById(userId);
        if (user.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "User not found"));
        }

        if (likeRepository.findByPostPostIDAndUserUserID(postId, userId).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "Post already liked by this user"));
        }

        Like like = new Like();
        like.setLikeID(nextLikeId());
        like.setTimestamp(Timestamp.from(Instant.now()));
        like.setPost(post.get());
        like.setUser(user.get());

        return ResponseEntity.status(HttpStatus.CREATED).body(likeRepository.save(like));
    }

    @DeleteMapping("/posts/{postId}/likes")
    public ResponseEntity<?> removeLike(@PathVariable Integer postId, @RequestParam Integer userId) {
        Optional<Like> like = likeRepository.findByPostPostIDAndUserUserID(postId, userId);
        if (like.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Like not found"));
        }

        likeRepository.deleteById(like.get().getLikeID());
        return ResponseEntity.ok(Map.of("message", "Like removed"));
    }

    @GetMapping("/posts/{postId}/likes")
    public ResponseEntity<?> getLikes(@PathVariable Integer postId) {
        if (!postRepository.existsById(postId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Post not found"));
        }
        List<Like> likes = likeRepository.findByPostPostID(postId);
        return ResponseEntity.ok(Map.of("count", likes.size(), "likes", likes));
    }

    private Integer nextLikeId() {
        return likeRepository.findTopByOrderByLikeIDDesc().map(like -> like.getLikeID() + 1).orElse(1);
    }
}
