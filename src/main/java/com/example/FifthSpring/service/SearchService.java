package com.example.FifthSpring.service;


import com.example.FifthSpring.model.SearchLog;
import com.example.FifthSpring.repository.SearchLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class SearchService {

    private final SearchLogRepository searchLogRepository;
    private final CacheManager cacheManager;
    private static final String LOCATION_COUNT_CACHE = "locationCountMap";
    private static final String LOCATION_SET_CACHE = "locationSet";
    private static final String LOCATION_SET_KEY = "locations";
    @Transactional
    public void saveSearchLog(String keyLocation){
        if (StringUtils.hasText(keyLocation)){
            searchLogRepository.save(SearchLog.builder().keyLocation(keyLocation).searchedAt(new Date()).build());
        }
    }

    public void increaseLocationCount(String keyLocation) {
        if (!StringUtils.hasText(keyLocation)) {
            return;
        }

        // 1. 장소별 카운트 증가 (merge는 원자적으로 동작)
        CaffeineCache countCache = (CaffeineCache) cacheManager.getCache(LOCATION_COUNT_CACHE);
        countCache.getNativeCache().asMap()
                .merge(keyLocation, 1L, (oldVal, newVal) -> (Long) oldVal + (Long) newVal);

        // 2. 현재 캐시에 저장된 장소 목록 갱신
        CaffeineCache setCache = (CaffeineCache) cacheManager.getCache(LOCATION_SET_CACHE);
        Set<String> locations = setCache.get(LOCATION_SET_KEY, ConcurrentHashMap::<String>newKeySet);
        locations.add(keyLocation);
    }



    @Transactional
    public void logAndCountKeyLocation(String keyLocation){
        saveSearchLog(keyLocation);
        increaseLocationCount(keyLocation);
    }

    public synchronized void decrementLocationCount(String keyLocation) {
        if (!StringUtils.hasText(keyLocation)) return;

        CaffeineCache countCache = (CaffeineCache) cacheManager.getCache(LOCATION_COUNT_CACHE);
        CaffeineCache setCache = (CaffeineCache) cacheManager.getCache(LOCATION_SET_CACHE);
        if (countCache == null) return;

        var countMap = countCache.getNativeCache().asMap();

        // 1) 키가 있을 때만 -1, 0 이하가 되면 null 반환 → 키 삭제
        countMap.computeIfPresent(keyLocation, (key, oldVal) -> {
            long newVal = (Long) oldVal - 1L;
            return newVal > 0 ? newVal : null;
        });

        // 2) 카운트 키가 사라졌다면 현재 장소 목록(locationSet)에서도 제거
        if (setCache != null && !countMap.containsKey(keyLocation)) {
            setCache.getNativeCache().asMap().computeIfPresent(LOCATION_SET_KEY, (k, v) -> {
                Set<String> set = (Set<String>) v;
                set.remove(keyLocation);
                return set;
            });
        }
    }
    @Transactional
    public void logAndUncountKeyLocation(String keyLocation){
        if (!StringUtils.hasText(keyLocation)) return;

        // 1) 로그 1건 삭제 (DB, 롤백 가능)
        searchLogRepository.findFirstByKeyLocationOrderBySearchedAtDesc(keyLocation)
                .ifPresent(searchLogRepository::delete);

        // 2) 캐시 변경은 커밋 성공 후에만
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                decrementLocationCount(keyLocation);

                Cache popular = cacheManager.getCache("popularLocations");
                if (popular != null) popular.clear();   // 랭킹 즉시 재계산되도록
            }
        });
    }



}
