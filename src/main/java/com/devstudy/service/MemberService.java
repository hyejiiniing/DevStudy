package com.devstudy.service;

import com.devstudy.form.SignupForm;
import java.util.List;
import com.devstudy.vo.BoardVO;
import com.devstudy.vo.MemberVO;

public interface MemberService {

    public int memberCnt(MemberVO vo) throws Exception;
    public int signup(SignupForm form) throws Exception;
    public MemberVO signin(MemberVO vo) throws Exception;
    public MemberVO signinKakao(Long kakaoId, String nickname) throws Exception;
    public MemberVO signinNaver(String naverId, String name, String email) throws Exception;
    record PostPage(List<BoardVO> posts, long total, int page, int pages) {}
    PostPage getMyPosts(Long memberIdx, int page);

    MemberVO getMyProfile(Long memberIdx);
    void changeNickname(Long memberIdx, String nickname);
}
