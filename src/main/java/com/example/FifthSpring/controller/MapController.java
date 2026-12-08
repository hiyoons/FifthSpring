package com.example.FifthSpring.controller;


import com.example.FifthSpring.dto.PlayListForm;

import com.example.FifthSpring.service.PlayListArticleService;
import com.example.FifthSpring.service.YoutubeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@Controller
@Slf4j
@RequestMapping("/map")
@RequiredArgsConstructor
public class MapController {
    private final YoutubeService youtubeService;


    @Value("${kakao.api.key}")
    private String apiKey;
    @GetMapping("/kakaomap")
    public String getKakaoMap(Model model){
        model.addAttribute("kakaoApiKey",apiKey);
        return "kakaomap";
    }


    @PostMapping("/location/music/add")
    @ResponseBody
    public String addLocationWithMusic(@RequestBody PlayListForm playListForm, BindingResult bindingResult, Principal principal){
        if(bindingResult.hasErrors()){

            return "kakaomap";
        }
        String email = principal.getName(); // 또는 @AuthenticationPrincipal
        log.info("이메일: "+email);
        log.info("playListForm 정보: "+playListForm);

        youtubeService.save(0L,playListForm,email);

        return "redirect:/playlist/all";
    }


}
