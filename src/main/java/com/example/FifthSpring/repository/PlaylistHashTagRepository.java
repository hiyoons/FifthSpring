package com.example.FifthSpring.repository;

import com.example.FifthSpring.model.PlayListArticle;
import com.example.FifthSpring.model.TagPlaylistMap;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PlaylistHashTagRepository extends JpaRepository<TagPlaylistMap,Long> {
    @Query("Select t from TagPlaylistMap t JOIN FETCH t.hashTag WHERE t.playListArticle.id = :id")
    List<TagPlaylistMap> findAllByPlayListArticleId(@Param(value="id") Long id);

    void deleteByPlayListArticle(PlayListArticle playListArticle);
}
