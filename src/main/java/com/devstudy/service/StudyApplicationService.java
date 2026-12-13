package com.devstudy.service;

import java.net.URI;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.devstudy.mapper.BoardMapper;
import com.devstudy.mapper.StudyApplicationMapper;
import com.devstudy.mapper.StudyNotificationMapper;
import com.devstudy.vo.BoardVO;
import com.devstudy.vo.StudyApplicantVO;
import com.devstudy.vo.StudyRecruitmentVO;
import com.devstudy.vo.StudyMeetingVO;

@Service
public class StudyApplicationService {
    private final StudyApplicationMapper mapper;

    private final BoardMapper boardMapper;

    private final StudyNotificationMapper notifications;

    public StudyApplicationService(StudyApplicationMapper mapper, BoardMapper boardMapper,
            StudyNotificationMapper notifications) {
        this.notifications = notifications;
        this.mapper = mapper;
        this.boardMapper = boardMapper;
    }

    public List<String> listConfirmedNicknames(int boardIdx, long viewerIdx) {
        return mapper.listConfirmedNicknames(boardIdx, viewerIdx);
    }

    public String findStatus(int boardIdx, long memberIdx) {
        return mapper.findStatus(boardIdx, memberIdx);
    }

    public List<StudyApplicantVO> listForOwner(int boardIdx, long ownerIdx) {
        return mapper.listForOwner(boardIdx, ownerIdx);
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean decide(int boardIdx, long ownerIdx, long applicantIdx, boolean approve) throws Exception {
        BoardVO board = lockStudy(boardIdx);
        Integer capacity = board.getStudyCapacity();
        long approved = approve && capacity != null ? mapper.countApproved(boardIdx) : 0;
        if (approve && capacity != null && approved >= capacity) {
            throw new IllegalArgumentException("모집 정원이 찼어요. 추가 승인하려면 정원을 늘려주세요.");
        }
        if (mapper.decide(boardIdx, ownerIdx, applicantIdx, approve ? "APPROVED" : "REJECTED") != 1) {
            return false;
        }
        if (approve && capacity != null && approved + 1 == capacity && !board.isStudyClosed()
                && mapper.setRecruitmentClosed(boardIdx, ownerIdx, true) != 1) {
            throw new IllegalStateException("정원이 찼지만 모집을 마감하지 못했어요.");
        }
        notifications.insert(applicantIdx, boardIdx, approve ? "APPROVED" : "REJECTED");
        return true;
    }

    public List<StudyRecruitmentVO> listRecruitmentsByOwner(long ownerIdx) {
        return mapper.listRecruitmentsByOwner(ownerIdx);
    }

    public List<StudyApplicantVO> listByApplicant(long memberIdx) {
        return mapper.listByApplicant(memberIdx);
    }

    public boolean cancelPending(int boardIdx, long memberIdx) {
        return mapper.cancelPending(boardIdx, memberIdx) == 1;
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean setRecruitmentClosed(int boardIdx, long ownerIdx, boolean closed) throws Exception {
        BoardVO board = lockStudy(boardIdx);
        if (!closed && board.getStudyCapacity() != null && mapper.countApproved(boardIdx) >= board.getStudyCapacity()) {
            throw new IllegalArgumentException("정원이 찼어요. 모집을 다시 열려면 정원을 늘려주세요.");
        }
        return mapper.setRecruitmentClosed(boardIdx, ownerIdx, closed) == 1;
    }

    @Transactional(rollbackFor = Exception.class)
    public String apply(int boardIdx, long memberIdx) throws Exception {
        BoardVO board = lockStudy(boardIdx);
        if (board.isStudyClosed()) {
            throw new IllegalArgumentException("모집이 마감된 스터디예요.");
        }

        try {
            if (mapper.apply(boardIdx, memberIdx) != 1) {
                throw new IllegalArgumentException("현재 이 스터디에 신청할 수 없어요.");
            }
        } catch (DuplicateKeyException e) {
            return "이미 신청한 스터디예요.";
        }
        notifications.insert(board.getMemberIdx(), boardIdx, "APPLIED");
        return "스터디 참여 신청을 보냈어요.";
    }
    public StudyMeetingVO findMeeting(int boardIdx, long viewerIdx) {
        return mapper.findMeeting(boardIdx, viewerIdx);
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean saveMeeting(int boardIdx, long ownerIdx, String dateTime, String location,
            String meetingUrl, String preparation) throws Exception {
        BoardVO board = lockStudy(boardIdx);
        if (!Objects.equals(board.getMemberIdx(), ownerIdx)) {
            throw new IllegalArgumentException("모집자만 모임 일정을 저장할 수 있어요.");
        }
        LocalDateTime meetingAt;
        try {
            meetingAt = LocalDateTime.parse(dateTime);
            if (meetingAt.getYear() < 1000 || meetingAt.getYear() > 9999
                    || meetingAt.getSecond() != 0 || meetingAt.getNano() != 0) {
                throw new IllegalArgumentException("올바른 모임 일시를 분 단위로 입력해주세요.");
            }
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("올바른 모임 일시를 입력해주세요.");
        }

        location = location.strip();
        meetingUrl = meetingUrl.strip();
        preparation = preparation.strip();
        if (location.isEmpty() && meetingUrl.isEmpty()) {
            throw new IllegalArgumentException("장소 또는 온라인 링크를 입력해주세요.");
        }
        if (location.codePointCount(0, location.length()) > 200 || meetingUrl.length() > 1000
                || preparation.codePointCount(0, preparation.length()) > 1000) {
            throw new IllegalArgumentException("장소는 200자, 링크와 준비물은 각각 1,000자까지 입력할 수 있어요.");
        }
        if (!meetingUrl.isEmpty()) {
            URI uri;
            try {
                uri = URI.create(meetingUrl);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("올바른 온라인 링크를 입력해주세요.");
            }
            if (uri.getHost() == null || uri.getRawUserInfo() != null
                    || !("https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme()))) {
                throw new IllegalArgumentException("온라인 링크는 http 또는 https 주소로 입력해주세요.");
            }
        }
        StudyMeetingVO meeting = new StudyMeetingVO(meetingAt, location, meetingUrl, preparation);
        if (meeting.equals(mapper.findMeeting(boardIdx, ownerIdx))) {
            return false;
        }
        mapper.saveMeeting(boardIdx, meeting);
        notifications.notifyMeetingChange(boardIdx);
        return true;
    }

    private BoardVO lockStudy(int boardIdx) throws Exception {
        BoardVO condition = new BoardVO();
        condition.setBoardIdx(boardIdx);
        BoardVO board = boardMapper.selectBoardForUpdate(condition);
        if (board == null || !Integer.valueOf(4).equals(board.getBoardType())) {
            throw new IllegalArgumentException("스터디 모집 글을 찾을 수 없어요.");
        }
        return board;
    }
}
