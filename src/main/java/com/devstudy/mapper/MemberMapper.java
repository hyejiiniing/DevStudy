package com.devstudy.mapper;

import com.devstudy.vo.MemberVO;

public interface MemberMapper {

	public int memberCnt(MemberVO vo) throws Exception;
	public int insertMember(MemberVO vo) throws Exception;
	public MemberVO selectMemberByEmail(MemberVO vo) throws Exception;
	
	// 카카오
	public MemberVO selectMemberByKakaoId(MemberVO vo) throws Exception;
	public int insertKakaoMember(MemberVO vo) throws Exception;
	public int updateKakaoNickname(MemberVO vo) throws Exception;
	
}