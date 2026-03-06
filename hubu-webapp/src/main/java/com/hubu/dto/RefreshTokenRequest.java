package com.hubu.dto;

import lombok.Data;

// 1. 新增刷新令牌请求DTO
@Data
public class RefreshTokenRequest {


    private String refreshToken;

}

