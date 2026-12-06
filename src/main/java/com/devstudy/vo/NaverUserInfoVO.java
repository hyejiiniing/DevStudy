package com.devstudy.vo;

public class NaverUserInfoVO {

    private final String naverId;
    private final String name;
    private final String email;

    public NaverUserInfoVO(String naverId, String name, String email) {
        this.naverId = naverId;
        this.name = name;
        this.email = email;
    }

    public String getNaverId() {
        return naverId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }
}