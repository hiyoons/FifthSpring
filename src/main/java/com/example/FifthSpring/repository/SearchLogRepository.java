package com.example.FifthSpring.repository;

import com.example.FifthSpring.dto.PopularLocationDto;
import com.example.FifthSpring.model.SearchLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SearchLogRepository extends JpaRepository<SearchLog,Long> {
    @Query("""
        SELECT new com.example.FifthSpring.dto.PopularLocationDto(s.keyLocation, COUNT(s))
        FROM SearchLog s
        WHERE s.searchedAt >= :since
        GROUP BY s.keyLocation
        ORDER BY COUNT(s) DESC
        """)
    List<PopularLocationDto> findPopularLocation(@Param("since")LocalDateTime since);

    Optional<SearchLog> findFirstByKeyLocationOrderBySearchedAtDesc(String keyLocation);

}
