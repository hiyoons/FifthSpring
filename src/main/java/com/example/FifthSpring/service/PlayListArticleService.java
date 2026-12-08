package com.example.FifthSpring.service;


import com.example.FifthSpring.dto.PlayListDto;
import com.example.FifthSpring.dto.ShortPlayListDto;
import com.example.FifthSpring.model.*;
import com.example.FifthSpring.repository.LikeRepository;
import com.example.FifthSpring.repository.MemberRepository;
import com.example.FifthSpring.repository.PlaylistArticleRepository;
import org.apache.coyote.BadRequestException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Service;

import java.util.List;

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
    public Page<PlayListDto> findAll(Pageable pageable) throws BadRequestException {
        return playlistArticleRepository.findAll(pageable).map(this::mapToPlayListDto);
    }



    public Page<PlayListDto> findByUserEmail(String userEmail,Pageable pageable){
        Page<PlayListDto> findByUserEmailAll= playlistArticleRepository.findByUserEmail(userEmail,pageable).map(this::mapToPlayListDto);
        return findByUserEmailAll;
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

    return playlistArticleRepository.findByTagName(tagName,pageable).map(this::simpleMapToPlaylistdto);

    }


    @Transactional
    public PlayListDto viewInc(Long id){

       playlistArticleRepository.increaseView(id);
       PlayListArticle playListArticle = playlistArticleRepository.findById(id).orElseThrow();

        return mapToPlayListDto(playListArticle);
    }
    @Transactional
    public boolean isLike(Long id,String email){


        List<PostLike> likedList = likeRepository.findAllByPlayListArticleId(id);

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
    public PlayListDto decreaseLike(Long id,String email) {

        /*lock 걸기*/
        PlayListArticle targetPost = playlistArticleRepository.findByIdWithPessimisticLock(id).orElseThrow();//정합성 테스트

        /*좋아요 삭제*/
        Member member = memberRepository.findByEmail(email).orElseThrow();
        int deleted = likeRepository.deleteByPlayListArticleIdAndMember(id,member.getId());
        if(deleted>0){
            playlistArticleRepository.decreaseLike(id);
        }



        return mapToPlayListDto(targetPost);

    }

    /* 유저가  좋아요 한 목록 */
    public Page<PlayListDto> findByUserLiked(String userEmail,Pageable pageable){
        Page<PlayListDto> findByUserEmailAll= playlistArticleRepository.findByUserEmail(userEmail,pageable).map(this::mapToPlayListDto);
        return findByUserEmailAll;
    }

}
