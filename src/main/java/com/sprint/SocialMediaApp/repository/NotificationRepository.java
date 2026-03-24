package com.sprint.SocialMediaApp.repository;

import com.sprint.SocialMediaApp.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NotificationRepository extends JpaRepository<Notification, Integer> {
    List<Notification> findByUserUserIDOrderByTimestampDesc(Integer userId);

    Optional<Notification> findTopByOrderByNotificationIDDesc();
}
