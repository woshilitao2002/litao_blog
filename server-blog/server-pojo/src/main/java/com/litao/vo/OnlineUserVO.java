package com.litao.vo;

import lombok.Data;

@Data
public class OnlineUserVO {
    private String token;
    private Long userId;
    private String username;
    private String ip;
    private String location;
    private String browser;
    private String os;
    private String loginTime;
}
