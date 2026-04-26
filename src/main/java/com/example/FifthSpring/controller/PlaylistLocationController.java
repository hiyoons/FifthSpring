package com.example.FifthSpring.controller;

import com.example.FifthSpring.dto.PlayListDto;
import com.example.FifthSpring.dto.PlayListForm;
import com.example.FifthSpring.dto.ShortPlayListDto;
import com.example.FifthSpring.service.PlayListArticleService;
import com.example.FifthSpring.service.YoutubeService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/playlist")
@RequiredArgsConstructor
public class PlaylistLocationController {

        private final PlayListArticleService playListArticleService;
        private final YoutubeService youtubeService;

        @Value("${kakao.api.key}")
         private String apiKey;

        @GetMapping("/all")
        public String getPlaylistMapList(@PageableDefault(size=10,sort="id",direction = Sort.Direction.DESC) Pageable pageable, Model model){

            Page<PlayListDto> page = playListArticleService.findAll(pageable);

            model.addAttribute("page",page);
            model.addAttribute("kakaoApiKey",apiKey);
            return "playlistarticle-all";

        }

        @GetMapping("/all/sorted/date")
        public String getPlaylistOrderByDate(@PageableDefault(size=10,sort="created",direction = Sort.Direction.DESC) Pageable pageable, Model model){
            Page<PlayListDto> page = playListArticleService.findAll(pageable);

            model.addAttribute("page",page);
            model.addAttribute("kakaoApiKey",apiKey);
            return "playlistarticle-all";
        }

        @GetMapping("/content")
        public String getPlayListContent(@AuthenticationPrincipal UserDetails userDetails,@RequestParam(name="id") long id, Model model){



            PlayListDto playListDto =  playListArticleService.viewInc(id); //조회수 증가
            //현재 사용자가 좋아요에 포함되면? true
            //현재 로그인한 사람?

            String email = userDetails.getUsername();
            Boolean liked = playListArticleService.isLike(id,email);
            model.addAttribute("liked",liked);
            model.addAttribute("playList",playListDto);
            model.addAttribute("kakaoApiKey",apiKey);

            return "playlistarticle-content";
        }

        @GetMapping("/content/edit/{id}")
        public String editPage(@PathVariable(name="id") long id,@ModelAttribute("playlist") PlayListForm playListForm,Model model){
            PlayListDto playListDto = playListArticleService.findById(playListForm.getId());

            playListForm.setId(playListDto.getId());
            playListForm.setAddress(playListDto.getAddress());
            playListForm.setTagList(playListDto.getTagList());
            playListForm.setSongList(playListDto.getSongList());
            playListForm.setLongitude(playListDto.getLongitude());
            playListForm.setLatitude(playListDto.getLatitude());


            model.addAttribute("kakaoApiKey",apiKey);

            return "playlistarticle-edit";

        }



        @PostMapping("/add")
        public String addLocationWithMusic(@RequestBody PlayListForm playListForm, BindingResult bindingResult,Model model){
            if(bindingResult.hasErrors()){
                model.addAttribute("kakaoApiKey",apiKey);

                return "kakaomap";
            }


            youtubeService.save(0L,playListForm);
            model.addAttribute("kakaoApiKey",apiKey);

            return "playlistarticle-all";
        }

        @PutMapping("/edit")
        @ResponseBody
        public String editPlaylist(@RequestBody PlayListForm playListForm, BindingResult bindingResult,Model model){
            if(bindingResult.hasErrors()){
                model.addAttribute("kakaoApiKey",apiKey);

                return "/playlist/content/edit/"+playListForm.getId();
            }

            youtubeService.update(playListForm);
            model.addAttribute("kakaoApiKey",apiKey);

        return "/playlist/content?id="+playListForm.getId();

        }

        @DeleteMapping("/delete")
        @ResponseBody
        public String deletePlaylist(@RequestParam(name="id") long id,Model model){
            youtubeService.delete(id);
            model.addAttribute("kakaoApiKey",apiKey);

            return "/playlist/all";

        }

    @GetMapping("/tag/{tagName}")
    public String getAllByTag(@PathVariable(name="tagName")  String tagName,@PageableDefault(size=10,sort="id",direction = Sort.Direction.DESC) Pageable pageable, Model model){
        Page<ShortPlayListDto> resultPage = playListArticleService.findByHashTag(tagName,pageable);
//        Page<PlayListDto> resultPage = playListArticleService.findByHashTag(tagName,pageable);

        model.addAttribute("page",resultPage);
        model.addAttribute("kakaoApiKey",apiKey);
        return "search-tag-list";

    }

    @PutMapping("/like/add")
    @ResponseBody
    public String addLikePost(@AuthenticationPrincipal UserDetails userDetails,@RequestParam(name="id") long id,Model model){
            String userEmail = userDetails.getUsername();
            PlayListDto playListDto = playListArticleService.addLike(id,userEmail);

        model.addAttribute("liked",true);

            model.addAttribute("playList",playListDto);
        model.addAttribute("kakaoApiKey",apiKey);
            return "redirect:/playlist/content?id="+id;
    }

    @PutMapping("/like/delete")
    @ResponseBody
    public String decreaseLikePost(@AuthenticationPrincipal UserDetails userDetails,@RequestParam(name="id") long id,Model model){
        String userEmail = userDetails.getUsername();
        PlayListDto playListDto = playListArticleService.decreaseLike(id,userEmail);

        model.addAttribute("playList",playListDto);

        model.addAttribute("liked",false);
        model.addAttribute("kakaoApiKey",apiKey);
        return "redirect:/playlist/content?id="+id;
    }




}


