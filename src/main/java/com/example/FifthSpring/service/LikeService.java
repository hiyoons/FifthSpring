package com.example.FifthSpring.service;

import com.example.FifthSpring.model.PostLike;
import com.example.FifthSpring.model.TagPlaylistMap;
import com.example.FifthSpring.repository.LikeRepository;
import com.example.FifthSpring.repository.PlaylistHashTagRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Transactional
@Service
public class LikeService {
    private final LikeRepository likeRepository;

    public List<PostLike> findLikeListByPlaylistArticleId(Long id) {

        return likeRepository.findAllByPlayListArticleId(id);
    }

}
