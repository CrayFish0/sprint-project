package com.sprint.SocialMediaApp.repository;

import com.sprint.SocialMediaApp.entity.Group;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GroupRepository extends JpaRepository<Group, Integer> {
    Optional<Group> findTopByOrderByGroupIDDesc();
}
