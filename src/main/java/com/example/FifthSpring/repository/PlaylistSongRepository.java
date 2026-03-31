package com.example.FifthSpring.repository;

import com.example.FifthSpring.model.PlayListArticle;
import com.example.FifthSpring.model.SongPlaylistMap;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PlaylistSongRepository extends JpaRepository<SongPlaylistMap,Long> {

    @Query("Select s from SongPlaylistMap s JOIN FETCH s.song WHERE s.playListArticle.id = :id")
    List<SongPlaylistMap> findAllByPlayListArticleId(@Param(value="id")Long  id);

}
