package com.sprint.SocialMediaApp.repository;

import com.sprint.SocialMediaApp.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MessageRepository extends JpaRepository<Message, Integer> {
    List<Message> findBySenderUserIDAndReceiverUserIDOrderByTimestampAsc(Integer senderId, Integer receiverId);

    List<Message> findBySenderUserIDOrReceiverUserIDOrderByTimestampDesc(Integer senderId, Integer receiverId);

    Optional<Message> findTopByOrderByMessageIDDesc();
}
