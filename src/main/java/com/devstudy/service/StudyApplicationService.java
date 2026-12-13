package com.devstudy.service;

import java.util.List;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import com.devstudy.mapper.StudyApplicationMapper;
import com.devstudy.vo.StudyApplicantVO;

@Service
public class StudyApplicationService {
    private final StudyApplicationMapper mapper;

    public StudyApplicationService(StudyApplicationMapper mapper) {
        this.mapper = mapper;
    }

    public String findStatus(int boardIdx, long memberIdx) {
        return mapper.findStatus(boardIdx, memberIdx);
    }

    public List<StudyApplicantVO> listForOwner(int boardIdx, long ownerIdx) {
        return mapper.listForOwner(boardIdx, ownerIdx);
    }

    public boolean decide(int boardIdx, long ownerIdx, long applicantIdx, boolean approve) {
        return mapper.decide(boardIdx, ownerIdx, applicantIdx, approve ? "APPROVED" : "REJECTED") == 1;
    }

    public String apply(int boardIdx, long memberIdx) {
        try {
            if (mapper.apply(boardIdx, memberIdx) == 1) {
                return "스터디 참여 신청을 보냈어요.";
            }
            throw new IllegalArgumentException("현재 이 스터디에 신청할 수 없어요.");
        } catch (DuplicateKeyException e) {
            return "이미 신청한 스터디예요.";
        }
    }
}
