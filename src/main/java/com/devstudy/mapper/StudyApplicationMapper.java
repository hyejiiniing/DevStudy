package com.devstudy.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.devstudy.vo.StudyApplicantVO;
import com.devstudy.vo.StudyRecruitmentVO;
import com.devstudy.vo.StudyMeetingVO;

public interface StudyApplicationMapper {
    String findStatus(@Param("boardIdx") int boardIdx, @Param("memberIdx") long memberIdx);

    List<StudyApplicantVO> listForOwner(@Param("boardIdx") int boardIdx,
            @Param("ownerIdx") long ownerIdx);

    int decide(@Param("boardIdx") int boardIdx, @Param("ownerIdx") long ownerIdx,
            @Param("applicantIdx") long applicantIdx, @Param("status") String status);

    List<StudyApplicantVO> listByApplicant(@Param("memberIdx") long memberIdx);

    int cancelPending(@Param("boardIdx") int boardIdx, @Param("memberIdx") long memberIdx);

    int setRecruitmentClosed(@Param("boardIdx") int boardIdx, @Param("ownerIdx") long ownerIdx,
            @Param("closed") boolean closed);

    List<String> listConfirmedNicknames(@Param("boardIdx") int boardIdx, @Param("viewerIdx") long viewerIdx);

    long countApproved(@Param("boardIdx") int boardIdx);

    List<StudyRecruitmentVO> listRecruitmentsByOwner(@Param("ownerIdx") long ownerIdx);

    StudyMeetingVO findMeeting(@Param("boardIdx") int boardIdx, @Param("viewerIdx") long viewerIdx);

    void saveMeeting(@Param("boardIdx") int boardIdx, @Param("meeting") StudyMeetingVO meeting);

    int apply(@Param("boardIdx") int boardIdx, @Param("memberIdx") long memberIdx);
}
