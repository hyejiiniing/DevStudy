package com.devstudy.vo;

import java.time.LocalDateTime;

public record StudyMeetingVO(LocalDateTime meetingAt, String location,
        String meetingUrl, String preparation) {}
