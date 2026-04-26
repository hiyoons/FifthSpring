package com.example.FifthSpring.repository;

import com.example.FifthSpring.model.PlayListArticle;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PlaylistArticleRepository extends JpaRepository<PlayListArticle,Long> {
    Optional<PlayListArticle> findById(Long id);
//비관적 락
//    @Lock(value = LockModeType.PESSIMISTIC_WRITE)
//    @Query("Select p from PlayListArticle p where p.id = :id")
//    @Transactional
//    Optional<PlayListArticle> findByIdWithPessimisticLock(@Param(value = "id") Long id);

    @Lock(LockModeType.OPTIMISTIC)
    @Query("Select p from PlayListArticle p where p.id = :id")
    Optional<PlayListArticle> findByIdWithOptimisticLock(@Param(value = "id") Long id);

    Page<PlayListArticle> findByIdIn(List<Long> ids, Pageable pageable);

    @Query("Select p from PlayListArticle p JOIN p.tagList tl JOIN tl.hashTag h where h.tagName = :tagName")
    Page<PlayListArticle> findByTagName(@Param(value="tagName")String tagName, Pageable pageable);

    @Modifying
    @Query("Update PlayListArticle p SET p.viewCnt = p.viewCnt + 1 where p.id = :articleId")
    void increaseView(@Param(value = "articleId") Long articleId);

    @Modifying
    @Query("Update PlayListArticle p SET p.likeCnt = p.likeCnt + 1 where p.id = :articleId")
    void increaseLike(@Param(value = "articleId") Long articleId);

//    @Modifying
//    @Transactional
//    @Query("Update PlayListArticle p SET p.likeCnt = p.likeCnt - 1 where p.id = :articleId")
//    void decreaseLike(@Param(value = "articleId") Long articleId);


}
