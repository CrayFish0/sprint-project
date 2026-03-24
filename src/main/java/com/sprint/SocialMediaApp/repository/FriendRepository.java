package com.sprint.SocialMediaApp.repository;

import com.sprint.SocialMediaApp.entity.Friend;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FriendRepository extends JpaRepository<Friend, Integer> {
    List<Friend> findByUser1UserIDOrUser2UserID(Integer userId1, Integer userId2);

    List<Friend> findByUser2UserIDAndStatus(Integer userId, Friend.Status status);

    Optional<Friend> findByUser1UserIDAndUser2UserID(Integer userId1, Integer userId2);

    Optional<Friend> findByUser2UserIDAndUser1UserID(Integer userId2, Integer userId1);

    Optional<Friend> findTopByOrderByFriendshipIDDesc();
}
