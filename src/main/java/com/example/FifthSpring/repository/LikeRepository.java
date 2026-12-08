package com.example.FifthSpring.repository;


import com.example.FifthSpring.model.Member;
import com.example.FifthSpring.model.PostLike;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface LikeRepository extends JpaRepository<PostLike,Long> {
    @Query("Select p from PostLike p WHERE p.playListArticle.id = :id")
    List<PostLike> findAllByPlayListArticleId(@Param(value="id") Long id);


    @Transactional
    @Query("Delete FROM PostLike p WHERE p.playListArticle.id = :id AND p.member.id = :memberId")
    @Modifying(clearAutomatically = true, flushAutomatically = true) //  1차 캐시 초기화
    int deleteByPlayListArticleIdAndMember(@Param(value="id") Long id, @Param(value="memberId") Long memberId);
}
