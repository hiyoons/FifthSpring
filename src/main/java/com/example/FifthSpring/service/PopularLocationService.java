package com.example.FifthSpring.service;

import com.example.FifthSpring.dto.PopularLocationDto;
import com.example.FifthSpring.repository.SearchLogRepository;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PopularLocationService {
    private final SearchLogRepository searchLogRepository;

    //캐시->인기 location 검색
    @Transactional
    @Cacheable(value = "popularLocations", key = "#days")
    public List<PopularLocationDto> searchPopularLocation(int days) throws BadRequestException {
        if (days<1 || days>365){
            throw new BadRequestException("조회 일 수 범위 해당 안됨");
        }
        LocalDateTime since = LocalDateTime.now().minusDays(days);
        return searchLogRepository.findPopularLocation(since);
    }
}

