package com.example.FifthSpring.controller;

import com.example.FifthSpring.dto.MemberForm;
import com.example.FifthSpring.repository.MemberRepository;
import com.example.FifthSpring.service.MemberService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class MainController {
    private final MemberService memberService;
    private final MemberRepository memberRepository;
    @GetMapping("/login")
    public String loginPage(){
        return "login";
    }


    @GetMapping("/register")
    public String signUpPage(Model model){
        model.addAttribute("member", new MemberForm());
        return "signup";
    }


    @PostMapping("/register")
    public String signUp(@Valid @ModelAttribute("member") MemberForm memberForm,
                         BindingResult bindingResult) {

        // 비밀번호 일치 확인
        if (!bindingResult.hasFieldErrors("password")
                && !memberForm.getPassword().equals(memberForm.getPasswordConfirm())) {
            bindingResult.rejectValue("passwordConfirm", "mismatch", "패스워드가 일치하지 않습니다");
        }

        // 이메일 중복 확인
        if (!bindingResult.hasFieldErrors("email")
                && memberRepository.existsByEmail(memberForm.getEmail())) {
            bindingResult.rejectValue("email", "duplicate", "이미 사용 중인 이메일입니다");
        }

        if (bindingResult.hasErrors()) {
            return "signup";
        }

        memberService.create(memberForm);
        return "redirect:/login";
    }
    @GetMapping("/mypage")
    public String myPage(Principal principal,Model model){
        String userName = principal.getName();

        model.addAttribute("username",principal.getName());
        return "myPage";
    }


}
