package com.devstudy.vo;

public class StudyRecruitmentVO {
    private int boardIdx;
    private String title;
    private boolean studyClosed;
    private Integer studyCapacity;
    private long approvedCount;
    private long pendingCount;

    public int getBoardIdx() { return boardIdx; }
    public String getTitle() { return title; }
    public boolean isStudyClosed() { return studyClosed; }
    public Integer getStudyCapacity() { return studyCapacity; }
    public long getApprovedCount() { return approvedCount; }
    public long getPendingCount() { return pendingCount; }
}
