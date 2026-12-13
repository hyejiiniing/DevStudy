package com.devstudy.vo;

import java.time.LocalDateTime;

public class StudyNotificationVO {
    private long notificationIdx;
    private int boardIdx;
    private String title;
    private String eventType;
    private LocalDateTime createdAt;
    private LocalDateTime readAt;

    public long getNotificationIdx() { return notificationIdx; }
    public int getBoardIdx() { return boardIdx; }
    public String getTitle() { return title; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public boolean isUnread() { return readAt == null; }
    public boolean isForOwner() { return "APPLIED".equals(eventType); }

    public boolean isMeetingUpdate() { return "MEETING_UPDATED".equals(eventType); }

    public String getMessage() {
        return switch (eventType) {
            case "APPLIED" -> "새로운 참여 신청이 들어왔어요.";
            case "APPROVED" -> "스터디 참여 신청이 승인됐어요.";
            case "REJECTED" -> "스터디 참여 신청이 거절됐어요.";
            case "MEETING_UPDATED" -> "다음 스터디 모임 일정이 등록되었거나 변경됐어요.";
            default -> "스터디 신청 상태가 변경됐어요.";
        };
    }
}
