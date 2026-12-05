package com.devstudy.vo;

public class KakaoUserInfoVO {

    private final Long kakaoId;
    private final String nickname;

    public KakaoUserInfoVO(Long kakaoId, String nickname) {
        this.kakaoId = kakaoId;
        this.nickname = nickname;
    }

    public Long getKakaoId() {
        return kakaoId;
    }

    public String getNickname() {
        return nickname;
    }
}