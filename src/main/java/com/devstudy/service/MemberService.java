package com.devstudy.service;

import com.devstudy.form.SignupForm;
import com.devstudy.vo.MemberVO;

public interface MemberService {

    public int memberCnt(MemberVO vo) throws Exception;
    public int signup(SignupForm form) throws Exception;
    public MemberVO signin(MemberVO vo) throws Exception;
    public MemberVO signinKakao(Long kakaoId, String nickname) throws Exception;
    public MemberVO signinNaver(String naverId, String name, String email) throws Exception;
    MemberVO getMyProfile(Long memberIdx);
    void changeNickname(Long memberIdx, String nickname);
}
