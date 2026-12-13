package com.devstudy.controller;

import java.util.UUID;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.devstudy.form.SignupForm;
import com.devstudy.service.BoardBookmarkService;
import com.devstudy.service.BoardCommentService;
import com.devstudy.service.MemberService;
import com.devstudy.service.StudyApplicationService;
import com.devstudy.vo.MemberVO;

@Controller
@RequestMapping("/member")
public class MemberController {

    private final MemberService memberService;

    private final BoardCommentService commentService;
    private final BoardBookmarkService bookmarkService;

    private final StudyApplicationService studyApplicationService;

    public MemberController(MemberService memberService, BoardCommentService commentService,
            BoardBookmarkService bookmarkService, StudyApplicationService studyApplicationService) {
        this.studyApplicationService = studyApplicationService;
        this.memberService = memberService;
        this.commentService = commentService;
        this.bookmarkService = bookmarkService;
    }

    @GetMapping("/signup")
    public String signupForm(HttpSession session) {

        if (session.getAttribute("signupToken") == null) {
            session.setAttribute(
                    "signupToken", UUID.randomUUID().toString());
        }

        return "member/signup";
    }

    @PostMapping("/signup")
    public String signup(
            @ModelAttribute("signupForm") SignupForm form,
            @RequestParam(value = "signupToken", required = false)
            String signupToken,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) throws Exception {

        try {
        	
            String expectedToken =
                    (String) session.getAttribute("signupToken");

            if (expectedToken == null
                    || !expectedToken.equals(signupToken)) {
                model.addAttribute(
                        "errorMessage",
                        "회원가입 화면을 새로 열고 다시 시도해주세요.");
                return "member/signup";
            }

            try {
                memberService.signup(form);
            } catch (IllegalArgumentException e) {
                model.addAttribute("errorMessage", e.getMessage());
                return "member/signup";
            }

            session.removeAttribute("signupToken");
            redirectAttributes.addFlashAttribute(
                    "successMessage", "회원가입이 완료되었습니다.");

            return "redirect:/home";

        } finally {

            form.setPassword(null);
            form.setPasswordConfirm(null);
        }
    }
    
    @GetMapping("/signin")
    public String signinForm(HttpSession session) {

        if (session.getAttribute("signinToken") == null) {
            session.setAttribute(
                    "signinToken", UUID.randomUUID().toString());
        }

        return "member/signin";
    }
    
    @PostMapping("/signin")
    public String signin(
            @RequestParam(value = "email", defaultValue = "") String email,
            @RequestParam(value = "password", defaultValue = "") String password,
            @RequestParam(value = "signinToken", required = false)
            String signinToken,
            HttpServletRequest request,
            Model model) throws Exception {

        HttpSession session = request.getSession();
        String expectedToken =
                (String) session.getAttribute("signinToken");

        if (expectedToken == null || !expectedToken.equals(signinToken)) {
            model.addAttribute(
                    "errorMessage", "로그인 화면을 새로 열고 다시 시도해주세요.");
            return "member/signin";
        }

        MemberVO vo = new MemberVO();
        vo.setEmail(email);
        vo.setPassword(password);

        MemberVO member;
        try {
            member = memberService.signin(vo);
        } finally {
            vo.setPassword(null);
        }

        if (member == null) {
            model.addAttribute(
                    "errorMessage", "이메일 또는 비밀번호를 확인해주세요.");
            return "member/signin";
        }

        request.changeSessionId();
        session.setMaxInactiveInterval(30 * 60);

        session.setAttribute("loginMemberIdx", member.getMemberIdx());
        session.setAttribute("loginNickname", member.getNickname());
        session.setAttribute("loginRole", member.getRole());
        session.removeAttribute("signinToken");

        return "redirect:/home";
    }
    
    @GetMapping("/mypage")
    public String mypage(HttpSession session, Model model,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "commentPage", defaultValue = "1") long commentPage,
            @RequestParam(name = "bookmarkPage", defaultValue = "1") long bookmarkPage) {
        Long id = (Long) session.getAttribute("loginMemberIdx");
        if (id == null) return "redirect:/member/signin";

        MemberVO profile = memberService.getMyProfile(id);
        if (profile == null) {
            session.invalidate();
            return "redirect:/member/signin";
        }
        if (session.getAttribute("profileToken") == null) {
            session.setAttribute("profileToken", UUID.randomUUID().toString());
        }
        model.addAttribute("profile", profile);
        model.addAttribute("joined", profile.getCreatedAt().toLocalDate());
        model.addAttribute("provider", profile.getNaverId() != null ? "네이버"
                : profile.getKakaoId() != null ? "카카오" : "이메일");
        MemberService.PostPage activity = memberService.getMyPosts(id, page);
        int start = ((activity.page() - 1) / 5) * 5 + 1;
        model.addAttribute("posts", activity.posts());
        model.addAttribute("postCount", activity.total());
        model.addAttribute("currentPage", activity.page());
        model.addAttribute("totalPages", activity.pages());
        model.addAttribute("startPage", start);
        model.addAttribute("endPage", Math.min(start + 4, activity.pages()));
        model.addAttribute("boardNames", new String[]{"", "커뮤니티", "AI", "자격증", "스터디"});
        BoardCommentService.CommentPage commentActivity = commentService.listByMember(id, commentPage);
        model.addAttribute("myComments", commentActivity.comments());
        model.addAttribute("commentCount", commentActivity.total());
        model.addAttribute("currentCommentPage", commentActivity.page());
        model.addAttribute("totalCommentPages", commentActivity.pages());
        BoardBookmarkService.BookmarkPage bookmarks = bookmarkService.listByMember(id, bookmarkPage);
        model.addAttribute("bookmarkedPosts", bookmarks.posts());
        model.addAttribute("bookmarkCount", bookmarks.total());
        model.addAttribute("currentBookmarkPage", bookmarks.page());
        model.addAttribute("totalBookmarkPages", bookmarks.pages());
        model.addAttribute("myStudyApplications", studyApplicationService.listByApplicant(id));
        model.addAttribute("myStudyRecruitments", studyApplicationService.listRecruitmentsByOwner(id));
        return "member/mypage";
    }

    @PostMapping("/mypage/study/cancel")
    public String cancelStudyApplication(@RequestParam("boardIdx") int boardIdx,
            @RequestParam("profileToken") String token, HttpSession session, RedirectAttributes flash) {
        Long memberIdx = (Long) session.getAttribute("loginMemberIdx");
        if (memberIdx == null) {
            return "redirect:/member/signin";
        }

        if (!token.equals(session.getAttribute("profileToken"))) {
            flash.addFlashAttribute("studyError", "페이지를 새로 열고 다시 시도해주세요.");
        } else if (studyApplicationService.cancelPending(boardIdx, memberIdx)) {
            flash.addFlashAttribute("studyMessage", "스터디 참여 신청을 취소했어요.");
        } else {
            flash.addFlashAttribute("studyError", "이미 처리되었거나 취소할 수 없는 신청이에요.");
        }
        return "redirect:/member/mypage#my-studies";
    }

    @PostMapping("/mypage/nickname")
    public String updateNickname(
            @RequestParam("nickname") String nickname,
            @RequestParam("profileToken") String token,
            HttpSession session, RedirectAttributes flash) {
        Long id = (Long) session.getAttribute("loginMemberIdx");
        if (id == null) return "redirect:/member/signin";
        if (!token.equals(session.getAttribute("profileToken"))) {
            flash.addFlashAttribute("errorMessage", "페이지를 새로 열고 다시 시도해주세요.");
            return "redirect:/member/mypage";
        }
        try {
            memberService.changeNickname(id, nickname);
            session.setAttribute("loginNickname", nickname.strip());
            session.removeAttribute("profileToken");
            flash.addFlashAttribute("successMessage", "닉네임을 변경했어요.");
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/member/mypage";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {

        session.invalidate();

        return "redirect:/home";
    }
}