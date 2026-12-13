package com.devstudy.vo;

import java.time.LocalDateTime;

public class StudyApplicantVO {
    private int boardIdx;
    private String boardTitle;
    private long memberIdx;
    private String nickname;
    private String status;
    private LocalDateTime createdAt;

    public int getBoardIdx() { return boardIdx; }
    public String getBoardTitle() { return boardTitle; }
    public long getMemberIdx() { return memberIdx; }
    public String getNickname() { return nickname; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public boolean isPending() { return "PENDING".equals(status); }

    public String getStatusLabel() {
        return switch (status) {
            case "APPROVED" -> "승인";
            case "REJECTED" -> "거절";
            default -> "승인 대기";
        };
    }
}
