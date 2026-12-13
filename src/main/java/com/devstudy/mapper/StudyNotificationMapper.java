package com.devstudy.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.devstudy.vo.StudyNotificationVO;

public interface StudyNotificationMapper {
    void insert(@Param("memberIdx") long memberIdx, @Param("boardIdx") int boardIdx,
            @Param("eventType") String eventType);

    void notifyMeetingChange(@Param("boardIdx") int boardIdx);

    long count(@Param("memberIdx") long memberIdx);

    long countUnread(@Param("memberIdx") long memberIdx);

    List<StudyNotificationVO> list(@Param("memberIdx") long memberIdx, @Param("offset") long offset);

    StudyNotificationVO find(@Param("memberIdx") long memberIdx, @Param("notificationIdx") long notificationIdx);

    int markAllRead(@Param("memberIdx") long memberIdx);

    void markRead(@Param("memberIdx") long memberIdx, @Param("notificationIdx") long notificationIdx);
}
