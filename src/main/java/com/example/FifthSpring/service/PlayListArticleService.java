package com.example.FifthSpring.service;


import com.example.FifthSpring.dto.PlayListDto;
import com.example.FifthSpring.dto.RankingDto;
import com.example.FifthSpring.dto.ShortPlayListDto;
import com.example.FifthSpring.model.*;
import com.example.FifthSpring.repository.LikeRepository;
import com.example.FifthSpring.repository.MemberRepository;
import com.example.FifthSpring.repository.PlaylistArticleRepository;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.retry.support.RetrySynchronizationManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PlayListArticleService {

    private final PlaylistArticleRepository playlistArticleRepository;
    private final LikeRepository likeRepository;
    private final MemberRepository memberRepository;

    private final PlayListHashTagService playListHashTagService;
    private final PlayListSongService playListSongService;
    private final LikeService likeService;

    private PlayListDto mapToPlayListDto(PlayListArticle playListArticle){
        // 굳이 찾을 필요가 없음
//        PlayListArticle targetArticle = playlistArticleRepository.findById(playListArticle.getId()).orElseThrow();
        List<TagPlaylistMap> tagPlaylistMaps =
                playListHashTagService.findHashtagListByPlaylistArticleId(playListArticle.getId());


        List<SongPlaylistMap> songPlaylistMaps=playListSongService.findSongListByPlayListId(playListArticle.getId());

        //좋아요 리스트
        List<PostLike> postLikeList = likeService.findLikeListByPlaylistArticleId(playListArticle.getId());

        List<HashTag> tagList = tagPlaylistMaps.stream().map(TagPlaylistMap::getHashTag).toList();

        List<Song> songList = songPlaylistMaps.stream().map(SongPlaylistMap::getSong).toList();

        return PlayListDto.builder().id(playListArticle.getId()).userEmail(playListArticle.getMember().getEmail()).latitude(playListArticle.getLatitude()).longitude(playListArticle.getLongitude()).songList(songList).tagList(tagList).likeList(postLikeList).created(playListArticle.getCreated()).updated(playListArticle.getUpdated()).address(playListArticle.getAddress()).viewCnt(playListArticle.getViewCnt()).likeCnt(playListArticle.getLikeCnt()).build();
    }

    private ShortPlayListDto simpleMapToPlaylistdto(PlayListArticle playListArticle){

        List<TagPlaylistMap> tagPlaylistMaps =
                playListHashTagService.findHashtagListByPlaylistArticleId(playListArticle.getId());

        List<HashTag> tagList = tagPlaylistMaps.stream().map(TagPlaylistMap::getHashTag).toList();
        return ShortPlayListDto.builder().id(playListArticle.getId()).tagList(tagList).address(playListArticle.getAddress()).latitude(playListArticle.getLatitude()).longitude(playListArticle.getLongitude()).build();
    }
    public Page<PlayListDto> findAll(Pageable pageable){
        return playlistArticleRepository.findAll(pageable).map(this::mapToPlayListDto);
    }

    public Page<PlayListDto> findAllOrderByDate(Pageable pageable){
        Sort sort = Sort.by("created").descending();
        pageable = PageRequest.of(0,10,sort);
        Page<PlayListDto> result = playlistArticleRepository.findAll(pageable).map(this::mapToPlayListDto);

        return result;
    }
    public PagedModel<PlayListDto> mapFindAll(Pageable pageable){
        Page<PlayListDto> findResponse = playlistArticleRepository.findAll(pageable).map(this::mapToPlayListDto);
        return new PagedModel<>(findResponse);
    }

    public PlayListDto findById(Long id){
        return playlistArticleRepository.findById(id).map(this::mapToPlayListDto).orElseThrow();
    }

    public Page<ShortPlayListDto> findByHashTag(String tagName,Pageable pageable){
//        //1. tagService를 사용해서 tagName관련된 모든 hASH TAG가져오기
//        List<HashTag> hashItems = hashTagService.findByTagName(tagName).stream().toList();
//        // 2. HashTag -> TagPlaylistMap -> PlaylistId 추출
//        List<Long> playlistIds = hashItems.stream()
//                .flatMap(item -> item.getHashTagPlayListmap().stream())
//                .map(map -> map.getPlayListArticle().getId())  // 필드명은 실제 엔티티에 맞게 수정
//                .distinct()
//                .toList();
//
////        // 3. 페이지네이션 적용
////
//        return playlistArticleRepository.findByIdIn(playlistIds,pageable)
//                .map(this::simpleMapToPlaylistdto);  // DTO 변환 메서드에 맞게 수정
    return playlistArticleRepository.findByTagName(tagName,pageable).map(this::simpleMapToPlaylistdto);

//        return playlistArticleRepository.findByIdIn(playlistIds,pageable).map(this::mapToPlayListDto);
    }


    @Transactional
    public PlayListDto viewInc(Long id){

       playlistArticleRepository.increaseView(id);
       PlayListArticle playListArticle = playlistArticleRepository.findById(id).orElseThrow();
        log.info("현재 조회 수: "+String.valueOf(playListArticle.getViewCnt()));
        return mapToPlayListDto(playListArticle);
    }
    @Transactional
    public boolean isLike(Long id,String email){


        List<PostLike> likedList = likeRepository.findAllByPlayListArticleId(id);

        //현재 로그인한 사용자가 LIKE했는지

        return likedList.stream().anyMatch(item-> item.getMember().getEmail().equals(email));
    }


    @Transactional
    public PlayListDto addLike(Long id,String email) {
        playlistArticleRepository.increaseLike(id);
        PlayListArticle targetPost =playlistArticleRepository.findById(id).orElseThrow();
        PostLike postLike = PostLike.builder().playListArticle(targetPost).member(memberRepository.findByEmail(email).orElseThrow()).build();
        likeRepository.save(postLike);

        return mapToPlayListDto(targetPost);

    }
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @Retryable(value={ObjectOptimisticLockingFailureException.class}
    , maxAttempts = 100,backoff = @Backoff(delay=50))
    public PlayListDto decreaseLike(Long id,String email) {
/* 비관적 락*/
//        /*lock 걸기*/
//        PlayListArticle targetPost = playlistArticleRepository.findByIdWithPessimisticLock(id).orElseThrow();//정합성 테스트
//        /*lock 걸린 상태에서 카운트 감소*/
//        playlistArticleRepository.decreaseLike(id);
//        /*좋아요 삭제*/
//        Member member = memberRepository.findByEmail(email).orElseThrow();
//        likeRepository.deleteByPlayListArticleIdAndMember(id,member.getId()); // 순서 변경
        System.out.println("재시도 횟수: " + RetrySynchronizationManager.getContext().getRetryCount());

        /* 낙관적 락 */
        PlayListArticle targetPost = playlistArticleRepository.findByIdWithOptimisticLock(id).orElseThrow();

        if (targetPost.getLikeCnt() <=0 )
        {
            throw new IllegalArgumentException("likeCnt는 0 이하가 될 수 없습니다");
        }
        targetPost.decreaseLike(); //엔티티 내부에서 likeCnt 처리
        Member member = memberRepository.findByEmail(email).orElseThrow();
        likeRepository.deleteByPlayListArticleIdAndMember(id,member.getId()); // member엔티티 변경


        return mapToPlayListDto(targetPost);

    }



}
