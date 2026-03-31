package com.example.FifthSpring.service;

import com.example.FifthSpring.dto.RankingDto;
import com.example.FifthSpring.model.*;
import com.example.FifthSpring.repository.HashtagRepository;
import com.example.FifthSpring.repository.PlaylistHashTagRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Transactional
@Service
public class PlayListHashTagService {
    private final HashTagService hashtagService;
    private final PlaylistHashTagRepository playlistHashTagRepository;
    private final HashtagRepository hashtagRepository;



    public void saveHashtag(PlayListArticle playListArticle, List<HashTag> hashTagList) {

        if(hashTagList.size() == 0) return;

        hashTagList.stream()
                .map(hashtag ->
                        hashtagService.findByTagName(hashtag.getTagName())
                                .orElseGet(() -> hashtagService.save(hashtag.getTagName())))
                .forEach(hashtag -> mapTagAndPlaylist(playListArticle.getId(), hashtag));
    }




    private void mapTagAndPlaylist(Long id, HashTag hashtag) {
        List<TagPlaylistMap> tagPlaylistMapList = playlistHashTagRepository.findAllByPlayListArticleId(id);

        PlayListArticle tagetPlaylist = tagPlaylistMapList.getLast().getPlayListArticle();
        TagPlaylistMap updateTagPlaylistMap = TagPlaylistMap.builder().playListArticle(tagetPlaylist).hashTag(hashtag).build();

        playlistHashTagRepository.save(updateTagPlaylistMap);
    }

    public List<TagPlaylistMap> findHashtagListByPlaylistArticleId(Long id) {

        return playlistHashTagRepository.findAllByPlayListArticleId(id);
    }




}
