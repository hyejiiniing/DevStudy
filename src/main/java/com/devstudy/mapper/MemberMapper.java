package com.devstudy.mapper;

import java.util.List;
import com.devstudy.vo.BoardVO;
import com.devstudy.vo.MemberVO;

public interface MemberMapper {

	public int memberCnt(MemberVO vo) throws Exception;
	public int insertMember(MemberVO vo) throws Exception;
	public MemberVO selectMemberByEmail(MemberVO vo) throws Exception;
	
	public MemberVO selectMyProfile(MemberVO vo);
    long countMyPosts(BoardVO condition);
    List<BoardVO> selectMyPosts(BoardVO condition);
    public int updateMyNickname(MemberVO vo);

    // 카카오
	public MemberVO selectMemberByKakaoId(MemberVO vo) throws Exception;
	public int insertKakaoMember(MemberVO vo) throws Exception;

	// 네이버
	public MemberVO selectMemberByNaverId(MemberVO vo) throws Exception;
	public int insertNaverMember(MemberVO vo) throws Exception;
	public int updateNaverMemberProfile(MemberVO vo) throws Exception;
}