package com.example.FifthSpring.controller;


import com.example.FifthSpring.dto.PopularLocationDto;
import com.example.FifthSpring.service.PopularLocationService;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchApiController {
    private final PopularLocationService popularLocationService;
    @GetMapping("/popular")
    public ResponseEntity<List<PopularLocationDto>> searchPopularLocations(@RequestParam(defaultValue = "7") int days) throws BadRequestException {
        return ResponseEntity.ok(popularLocationService.searchPopularLocation(days));
    }
}
