package com.sprint.SocialMediaApp.service;

import com.sprint.SocialMediaApp.entity.Friend;
import com.sprint.SocialMediaApp.repository.FriendRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class FriendService {

    private final FriendRepository friendRepository;

    public FriendService(FriendRepository friendRepository) {
        this.friendRepository = friendRepository;
    }

    public List<Friend> findAll() {
        return friendRepository.findAll();
    }

    public Optional<Friend> findById(Integer id) {
        return friendRepository.findById(id);
    }

    public Friend save(Friend friend) {
        return friendRepository.save(friend);
    }

    public void deleteById(Integer id) {
        friendRepository.deleteById(id);
    }
}
