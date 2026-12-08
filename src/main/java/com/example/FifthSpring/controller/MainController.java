package com.example.FifthSpring.controller;

import com.example.FifthSpring.dto.MemberForm;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class MainController {

    @GetMapping("/login")
    public String loginPage(){
        return "login";
    }


    @GetMapping("/join")
    public String signUpPage(Model model){
        model.addAttribute("member", new MemberForm());
        return "signup";
    }

    @GetMapping("/mypage")
    public String myPage(Principal principal,Model model){
        String userName = principal.getName();

        model.addAttribute("username",principal.getName());
        return "myPage";
    }


}
