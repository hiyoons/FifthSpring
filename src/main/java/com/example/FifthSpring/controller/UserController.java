package com.example.FifthSpring.controller;

import com.example.FifthSpring.dto.MemberDto;
import com.example.FifthSpring.dto.MemberForm;
import com.example.FifthSpring.service.MemberService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class UserController {

    private final MemberService memberService;
    @PostMapping("/join")
    public String signUp(@Valid @ModelAttribute("member") MemberForm memberForm, BindingResult bindingResult){

        if(bindingResult.hasErrors()){
            return "join";
        }
        memberService.create(memberForm);
        return "login";
    }



}

