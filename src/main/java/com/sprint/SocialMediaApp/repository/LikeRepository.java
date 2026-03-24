package com.sprint.SocialMediaApp.repository;

import com.sprint.SocialMediaApp.entity.Like;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LikeRepository extends JpaRepository<Like, Integer> {
    List<Like> findByPostPostID(Integer postId);

    Optional<Like> findByPostPostIDAndUserUserID(Integer postId, Integer userId);

    Optional<Like> findTopByOrderByLikeIDDesc();
}
