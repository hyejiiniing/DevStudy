package com.devstudy.controller;

import java.util.UUID;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import com.devstudy.service.MemberService;
import com.devstudy.service.NaverLoginService;
import com.devstudy.vo.MemberVO;
import com.devstudy.vo.NaverUserInfoVO;

@Controller
@RequestMapping("/member/naver")
public class NaverController {

    private final NaverLoginService naverLoginService;
    private final MemberService memberService;

    public NaverController(
            NaverLoginService naverLoginService,
            MemberService memberService) {

        this.naverLoginService = naverLoginService;
        this.memberService = memberService;
    }

    // 네이버 로그인 화면으로 이동
    @GetMapping("/login")
    public String login(HttpSession session) {

        String state = UUID.randomUUID().toString();

        session.setAttribute("naverLoginState", state);
        session.setAttribute(
                "naverLoginStartedAt",
                System.currentTimeMillis());

        return "redirect:" + naverLoginService.createLoginUrl(state);
    }

    // 네이버 인증 후 회원 등록 및 로그인
    @GetMapping("/callback")
    public String callback(
            @RequestParam(name = "code", required = false) String code,
            @RequestParam(name = "state", required = false) String state,
            @RequestParam(name = "error", required = false) String error,
            HttpServletRequest request) throws Exception {

        HttpSession session = request.getSession(false);

        if (session == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "로그인 세션이 없습니다. 네이버 로그인을 다시 시작해주세요.");
        }

        synchronized (session) {
            String expectedState =
                    (String) session.getAttribute("naverLoginState");

            Long startedAt =
                    (Long) session.getAttribute("naverLoginStartedAt");

            if (state == null
                    || expectedState == null
                    || !expectedState.equals(state)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "올바르지 않은 로그인 요청입니다.");
            }

            session.removeAttribute("naverLoginState");
            session.removeAttribute("naverLoginStartedAt");

            long elapsed = startedAt == null
                    ? -1
                    : System.currentTimeMillis() - startedAt;

            if (elapsed < 0 || elapsed > 5 * 60 * 1000L) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "로그인 요청이 만료되었습니다. 다시 시작해주세요.");
            }
        }

        if (error != null) {
            return "redirect:/member/signin";
        }

        if (code == null || code.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "네이버 인증 코드가 전달되지 않았습니다.");
        }

        // 네이버 사용자 정보 조회
        NaverUserInfoVO naverUser;

        try {
            naverUser = naverLoginService.getNaverUser(code, state);

        } catch (IllegalStateException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    e.getMessage());
        }

        // 기존 회원 조회 또는 신규 회원 등록
        MemberVO member;

        try {
            member = memberService.signinNaver(
                    naverUser.getNaverId(),
                    naverUser.getName(),
                    naverUser.getEmail());

        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    e.getMessage());
        }

        // 로그인 세션 생성
        session.invalidate();

        HttpSession loginSession = request.getSession(true);
        loginSession.setMaxInactiveInterval(30 * 60);

        loginSession.setAttribute(
                "loginMemberIdx", member.getMemberIdx());

        loginSession.setAttribute(
                "loginNickname", member.getNickname());

        loginSession.setAttribute(
                "loginRole", member.getRole());

        return "redirect:/home";
    }
}