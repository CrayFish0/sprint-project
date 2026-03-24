package com.sprint.SocialMediaApp.controller;

import com.sprint.SocialMediaApp.entity.Comment;
import com.sprint.SocialMediaApp.entity.Post;
import com.sprint.SocialMediaApp.entity.User;
import com.sprint.SocialMediaApp.repository.CommentRepository;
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
public class CommentController {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;

    public CommentController(CommentRepository commentRepository, PostRepository postRepository,
            UserRepository userRepository) {
        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
        this.userRepository = userRepository;
    }

    @PostMapping("/posts/{postId}/comments")
    public ResponseEntity<?> createComment(@PathVariable Integer postId, @RequestBody CreateCommentRequest request) {
        if (request.userId() == null || request.commentText() == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "userId and commentText are required"));
        }

        Optional<Post> post = postRepository.findById(postId);
        if (post.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Post not found"));
        }

        Optional<User> user = userRepository.findById(request.userId());
        if (user.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "User not found"));
        }

        Comment comment = new Comment();
        comment.setCommentID(nextCommentId());
        comment.setComment_text(request.commentText());
        comment.setTimestamp(Timestamp.from(Instant.now()));
        comment.setPost(post.get());
        comment.setUser(user.get());

        return ResponseEntity.status(HttpStatus.CREATED).body(commentRepository.save(comment));
    }

    @GetMapping("/posts/{postId}/comments")
    public ResponseEntity<?> getCommentsByPost(@PathVariable Integer postId) {
        if (!postRepository.existsById(postId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Post not found"));
        }

        List<Comment> comments = commentRepository.findByPostPostID(postId);
        return ResponseEntity.ok(comments);
    }

    @PutMapping("/comments/{commentId}")
    public ResponseEntity<?> updateComment(@PathVariable Integer commentId, @RequestBody UpdateCommentRequest request) {
        Optional<Comment> optionalComment = commentRepository.findById(commentId);
        if (optionalComment.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Comment not found"));
        }

        Comment comment = optionalComment.get();
        if (request.commentText() != null) {
            comment.setComment_text(request.commentText());
        }

        return ResponseEntity.ok(commentRepository.save(comment));
    }

    @DeleteMapping("/comments/{commentId}")
    public ResponseEntity<?> deleteComment(@PathVariable Integer commentId) {
        if (!commentRepository.existsById(commentId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Comment not found"));
        }

        commentRepository.deleteById(commentId);
        return ResponseEntity.ok(Map.of("message", "Comment deleted"));
    }

    private Integer nextCommentId() {
        return commentRepository.findTopByOrderByCommentIDDesc().map(c -> c.getCommentID() + 1).orElse(1);
    }

    public record CreateCommentRequest(Integer userId, String commentText) {
    }

    public record UpdateCommentRequest(String commentText) {
    }
}
