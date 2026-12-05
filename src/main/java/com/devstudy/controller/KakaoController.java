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

import com.devstudy.service.KakaoLoginService;
import com.devstudy.service.MemberService;
import com.devstudy.vo.MemberVO;
import com.devstudy.vo.KakaoUserInfoVO;

@Controller
@RequestMapping("/member/kakao")
public class KakaoController {

    private final KakaoLoginService kakaoLoginService;
    private final MemberService memberService;

    public KakaoController(
            KakaoLoginService kakaoLoginService,
            MemberService memberService) {

        this.kakaoLoginService = kakaoLoginService;
        this.memberService = memberService;
    }

    // 카카오 로그인 화면으로 이동
    @GetMapping("/login")
    public String login(HttpSession session) {

        String state = UUID.randomUUID().toString();

        session.setAttribute("kakaoLoginState", state);
        session.setAttribute(
                "kakaoLoginStartedAt",
                System.currentTimeMillis());

        return "redirect:" + kakaoLoginService.createLoginUrl(state);
    }

    // 카카오 인증 후 회원 등록 및 로그인 처리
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
                    "로그인 세션이 없습니다. 카카오 로그인을 다시 시작해주세요.");
        }

        // 로그인 요청 검증
        synchronized (session) {
            String expectedState =
                    (String) session.getAttribute("kakaoLoginState");

            Long startedAt =
                    (Long) session.getAttribute("kakaoLoginStartedAt");

            if (state == null
                    || expectedState == null
                    || !expectedState.equals(state)) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "올바르지 않은 로그인 요청입니다.");
            }

            // 검증한 요청은 다시 사용할 수 없도록 제거
            session.removeAttribute("kakaoLoginState");
            session.removeAttribute("kakaoLoginStartedAt");

            long elapsed = startedAt == null
                    ? -1
                    : System.currentTimeMillis() - startedAt;

            // 로그인 시작 후 5분 이내인지 확인
            if (elapsed < 0 || elapsed > 5 * 60 * 1000L) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "로그인 요청이 만료되었습니다. 다시 시작해주세요.");
            }
        }

        // 인증이 취소되거나 실패하면 로그인 화면으로 이동
        if (error != null) {
            return "redirect:/member/signin";
        }

        if (code == null || code.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "카카오 인증 코드가 전달되지 않았습니다.");
        }

        // 카카오 사용자 번호 조회
        KakaoUserInfoVO kakaoUser;

        try {
            kakaoUser = kakaoLoginService.getKakaoUser(code);
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    e.getMessage());
        }

        MemberVO member;

        try {
            member = memberService.signinKakao(
                    kakaoUser.getKakaoId(),
                    kakaoUser.getNickname());

        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    e.getMessage());
        }

        // 기존 세션 종료 후 로그인 세션 생성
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