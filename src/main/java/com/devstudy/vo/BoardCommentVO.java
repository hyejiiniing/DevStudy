package com.devstudy.vo;

import java.time.LocalDateTime;

public class BoardCommentVO {
    private int boardIdx;
    private String boardTitle;
    private String preview;
    private long commentIdx;
    private long memberIdx;
    private String nickname;
    private String content;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public int getBoardIdx() { return boardIdx; }
    public String getBoardTitle() { return boardTitle; }
    public String getPreview() { return preview; }
    public long getCommentIdx() { return commentIdx; }
    public long getMemberIdx() { return memberIdx; }
    public String getNickname() { return nickname; }
    public String getContent() { return content; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
