package com.example.FifthSpring.service;

import com.example.FifthSpring.dto.RankingDto;
import com.example.FifthSpring.model.HashTag;
import com.example.FifthSpring.repository.HashtagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Transactional
@Service
public class HashTagService {

    private final HashtagRepository hashtagRepository;
    //레디스
//    private final RedisTemplate<String,String> redisTemplate;

    public Optional<HashTag> findByTagName(String tagName) {

        return hashtagRepository.findByTagName(tagName);
    }

    public HashTag save(String tagName) {
        return hashtagRepository.save(HashTag.builder().tagName(tagName).build());
    }



//    public List<RankingDto> searchHashtagRank() {
//        String key = "rank";
//        ZSetOperations<String,String> ZSetOperation = redisTemplate.opsForZSet();
//        Set<ZSetOperations.TypedTuple<String>> typeTuples = ZSetOperation.reverseRangeByScoreWithScores(key,0,10);
//        return typeTuples.stream().map(RankingDto::convertToRankingDto).collect(Collectors.toList());
//    }
}
