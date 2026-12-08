package com.example.FifthSpring.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.cache.support.SimpleCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;

@EnableCaching
@Configuration
public class CacheConfig {

    @Bean
    public CacheManager cacheManager() {
        SimpleCacheManager cacheManager = new SimpleCacheManager();
        //인기 장소 카운팅하는 캐시
        CaffeineCache locationCountMap = new CaffeineCache(
                "locationCountMap",
                Caffeine.newBuilder().maximumSize(10000).build()
        );

        //인기 장소 조회하는 캐시
        CaffeineCache popularLocations = new CaffeineCache(
                "popularLocations",
                Caffeine.newBuilder().maximumSize(365).expireAfterWrite(1,TimeUnit.MINUTES).build()
        );

        //현재 캐시에 저장된 장소 목록
        CaffeineCache locationSet = new CaffeineCache("locationSet",
                Caffeine.newBuilder().maximumSize(1).build());


        cacheManager.setCaches(Arrays.asList(locationCountMap,popularLocations,locationSet));                    // 최대 1,000개 항목 유지
        return cacheManager;
    }
}
