package com.sprint.SocialMediaApp.service;

import com.sprint.SocialMediaApp.entity.Like;
import com.sprint.SocialMediaApp.repository.LikeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class LikeService {

    private final LikeRepository likeRepository;

    public LikeService(LikeRepository likeRepository) {
        this.likeRepository = likeRepository;
    }

    public List<Like> findAll() {
        return likeRepository.findAll();
    }

    public Optional<Like> findById(Integer id) {
        return likeRepository.findById(id);
    }

    public Like save(Like like) {
        return likeRepository.save(like);
    }

    public void deleteById(Integer id) {
        likeRepository.deleteById(id);
    }
}
