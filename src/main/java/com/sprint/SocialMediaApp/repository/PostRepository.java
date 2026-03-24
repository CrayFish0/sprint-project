package com.sprint.SocialMediaApp.repository;

import com.sprint.SocialMediaApp.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PostRepository extends JpaRepository<Post, Integer> {
    List<Post> findByUserUserID(Integer userId);

    List<Post> findByUserUserIDInOrderByTimestampDesc(List<Integer> userIds);

    Optional<Post> findTopByOrderByPostIDDesc();
}
