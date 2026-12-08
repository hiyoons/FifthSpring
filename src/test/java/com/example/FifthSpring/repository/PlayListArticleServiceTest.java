package com.example.FifthSpring.repository;

import com.example.FifthSpring.model.*;
import com.example.FifthSpring.service.HashTagService;
import com.example.FifthSpring.service.PlayListArticleService;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.jdbc.Sql;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.*;
//@Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD,
//        statements = "SET REFERENTIAL_INTEGRITY FALSE") // 외래키 무시하고 삭제
//@Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD,
//        statements = {"TRUNCATE TABLE post_like",
//                "TRUNCATE TABLE play_list_article",
//                "TRUNCATE TABLE member"})

@SpringBootTest
public class PlayListArticleServiceTest {
    @Autowired
    private PlaylistArticleRepository playlistArticleRepository;

    @Autowired
    private LikeRepository likeRepository;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private PlayListArticleService playListArticleService;


    @Autowired
    private EntityManager em;
    //영속성 컨텍스트 초기화

    private Long articleId;

    private List<Member> members = new ArrayList<>();

    @BeforeEach
    public void setUp() {
        // 20명의 멤버 생성
        for (int i = 1; i <= 20; i++) {
            Member member = Member.builder()
                    .email("user" + i + "@gmail.com")
                    .password("12345678")
                    .name("m" + i)
                    .build();
            memberRepository.save(member);
            members.add(member);
        }

        PlayListArticle ar1 = PlayListArticle.builder()
                .member(members.get(0)) // m1이 작성자
                .address("대한민국")
                .created(new Date())
                .updated(new Date())
                .viewCnt(0)
                .likeCnt(20) // 좋아요 20개로 초기화
                .build();
        //노래 목록
        List<SongPlaylistMap> songList = new ArrayList<SongPlaylistMap>();
        SongPlaylistMap song1 = SongPlaylistMap.builder().song(new Song("hello","nagklnsknglsn")).playListArticle(ar1).build();
        SongPlaylistMap song2 = SongPlaylistMap.builder().song(new Song("Spring","nagklnsknglsn")).playListArticle(ar1).build();
        songList.add(song1);
        songList.add(song2);
        ar1.setSongList(songList);

        //태그리스트
        List<TagPlaylistMap> tagList = new ArrayList<TagPlaylistMap>();
        TagPlaylistMap tag1 = TagPlaylistMap.builder().hashTag(new HashTag("h1")).playListArticle(ar1).build();
        TagPlaylistMap tag2 = TagPlaylistMap.builder().hashTag(new HashTag("h2")).playListArticle(ar1).build();
        tagList.add(tag1);
        tagList.add(tag2);
        ar1.setTagList(tagList);

        // 20명 전원 좋아요 등록
        List<PostLike> postLikes = new ArrayList<>();
        for (Member member : members) {
            PostLike like = PostLike.builder()
                    .member(member)
                    .playListArticle(ar1)
                    .build();
            postLikes.add(like);
        }
        ar1.setLikeList(postLikes);

        PlayListArticle playListArticle =playlistArticleRepository.save(ar1);
        articleId = playListArticle.getId();
    }
    @AfterEach
    public void tearDown() {
        // 저장된 데이터 역순으로 삭제
        likeRepository.deleteAll();
        playlistArticleRepository.deleteAll();
        memberRepository.deleteAll();
        members.clear();
    }

//    @Test
//    @DisplayName("좋아요 동시에 취소했을 때")
//    public void concurrent() throws InterruptedException {
//        int threadCnt = 20;
//        ExecutorService executorService = Executors.newFixedThreadPool(threadCnt);
//        CountDownLatch startLatch = new CountDownLatch(1);  // 동시 출발 신호
//        CountDownLatch doneLatch = new CountDownLatch(threadCnt);
//        AtomicInteger successCount = new AtomicInteger(0);
//        AtomicInteger failCount = new AtomicInteger(0);
//
//
//
//        // When - 20명 동시에 좋아요 취소
//        for (int i = 0; i < threadCnt; i++) {
//            final Member member = members.get(i);
//            executorService.submit(() -> {
//                try {
//                    startLatch.await(); // 모든 스레드 대기
//                    playListArticleService.decreaseLike(articleId,member.getEmail());
//                    successCount.incrementAndGet();
//                } catch (Exception e) {
//                    failCount.incrementAndGet();
//                    e.printStackTrace();
//                } finally {
//                    doneLatch.countDown();
//                }
//            });
//        }
//        startLatch.countDown(); // 20개 스레드 동시 출발
//        doneLatch.await();      // 모든 스레드 완료 대기
//        executorService.shutdown();
////        em.clear(); // 1차 캐시 초기화
//        // Then
//        PlayListArticle result = playlistArticleRepository.findByIdWithPessimisticLock(articleId).orElseThrow();//비관적락 적용
//
//        System.out.println("초기 좋아요 수: 20");
//        System.out.println("성공한 취소 수: " + successCount.get());
//        System.out.println("실패한 취소 수: " + failCount.get());
//        System.out.println("최종 좋아요 수: " + result.getLikeCnt());
//        System.out.println("좋아요 누른 사람: "+result.getLikeList());
//        assertThat(result.getLikeCnt()).isGreaterThanOrEqualTo(0); // 음수 방지
//        assertThat(result.getLikeCnt()).isEqualTo(0);              // 20명 모두 취소했으므로 0
//        assertThat(result.getLikeList().size()).isEqualTo(0);              // 좋아요 목록도 비어있어야 함
//    }

    @Test
    @DisplayName("낙관적 락 테스트")
    public void optimistic_test()throws InterruptedException{
        //given
        int threadCount = 20;
        ExecutorService executorService = Executors.newFixedThreadPool(32);
        CountDownLatch latch = new CountDownLatch(threadCount);
        System.out.println("초기 좋아요 수:"+playlistArticleRepository.findById(articleId).orElseThrow().getLikeCnt());
        for(int i=0;i<threadCount;i++){
            final Member member = members.get(i);
            executorService.submit(()->{

                try{
                    playListArticleService.decreaseLike(articleId,member.getEmail());
                    System.out.println("좋아요 취소: "+member.getEmail());
                } catch(Exception e){
                    System.out.println("감소 실패 에러: "+e.getMessage());

                }finally {
                    latch.countDown();
                }
            });
        }

        latch.await();


        //then
        PlayListArticle playListArticle = playlistArticleRepository.findById(articleId).orElseThrow();
        assertThat(playListArticle.getLikeCnt()).isEqualTo(0);
        assertTrue(playListArticle.getLikeList().isEmpty());

    }
}