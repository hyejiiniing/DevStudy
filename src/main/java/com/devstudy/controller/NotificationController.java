package com.devstudy.controller;

import java.util.UUID;

import javax.servlet.DispatcherType;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.devstudy.mapper.StudyNotificationMapper;
import com.devstudy.vo.StudyNotificationVO;

@Controller
public class NotificationController {
    private final StudyNotificationMapper notifications;

    public NotificationController(StudyNotificationMapper notifications) {
        this.notifications = notifications;
    }

    @GetMapping("/notifications")
    public String list(@RequestParam(name = "page", defaultValue = "1") long requestedPage,
            HttpSession session, Model model) {
        Long memberIdx = (Long) session.getAttribute("loginMemberIdx");
        if (memberIdx == null) {
            return "redirect:/member/signin";
        }
        if (session.getAttribute("notificationToken") == null) {
            session.setAttribute("notificationToken", UUID.randomUUID().toString());
        }

        long pages = Math.max(1, Math.ceilDiv(notifications.count(memberIdx), 20));
        long page = Math.max(1, Math.min(requestedPage, pages));
        model.addAttribute("notifications", notifications.list(memberIdx, (page - 1) * 20));
        model.addAttribute("hasUnreadNotifications", notifications.countUnread(memberIdx) > 0);
        model.addAttribute("page", page);
        model.addAttribute("pages", pages);
        return "member/notifications";
    }

    @PostMapping("/notifications/open")
    public String open(@RequestParam("notificationIdx") long notificationIdx,
            @RequestParam("token") String token, HttpSession session) {
        Long memberIdx = (Long) session.getAttribute("loginMemberIdx");
        if (memberIdx == null) {
            return "redirect:/member/signin";
        }
        if (!token.equals(session.getAttribute("notificationToken"))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "알림 목록을 다시 열어주세요.");
        }

        StudyNotificationVO notification = notifications.find(memberIdx, notificationIdx);
        if (notification == null) {
            return "redirect:/notifications";
        }
        notifications.markRead(memberIdx, notificationIdx);
        String section = notification.isMeetingUpdate() ? "#study-meeting"
                : notification.isForOwner() ? "#study-applicants" : "#study-application";
        return "redirect:/board/detail?boardIdx=" + notification.getBoardIdx() + section;
    }

    @PostMapping("/notifications/read-all")
    public String readAll(@RequestParam("token") String token,
            @RequestParam(name = "page", defaultValue = "1") long page,
            HttpSession session, RedirectAttributes redirect) {
        Long memberIdx = (Long) session.getAttribute("loginMemberIdx");
        if (memberIdx == null) {
            return "redirect:/member/signin";
        }
        if (!token.equals(session.getAttribute("notificationToken"))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "알림 목록을 다시 열어주세요.");
        }

        int updated = notifications.markAllRead(memberIdx);
        redirect.addFlashAttribute("readAllMessage", updated == 0
                ? "읽지 않은 알림이 없어요."
                : "알림을 모두 읽음 처리했어요.");
        redirect.addAttribute("page", Math.max(1, page));
        return "redirect:/notifications";
    }

    @RequestMapping("/notifications/count")
    public String count(HttpServletRequest request, Model model) {
        if (request.getDispatcherType() != DispatcherType.INCLUDE) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        HttpSession session = request.getSession(false);
        Long memberIdx = session == null ? null : (Long) session.getAttribute("loginMemberIdx");
        model.addAttribute("unreadNotificationCount", memberIdx == null ? 0 : notifications.countUnread(memberIdx));
        return "common/notification-count";
    }
}
