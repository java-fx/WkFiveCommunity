package com.hubu.controller;

import com.hubu.dto.JwtAuthenticationResponse;
import com.hubu.dto.LoginRequest;
import com.hubu.dto.RefreshTokenRequest;
import com.hubu.exception.UserLockedException;
import com.hubu.model.DSResponse;
import com.hubu.model.Status;
import com.hubu.service.AuthenticationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "认证管理", description = "用户登录、令牌刷新、退出登录接口")
public class AuthController {

    private final AuthenticationService authenticationService;

    @PostMapping("/login")
    @Operation(
            summary = "用户登录",
            description = "使用用户名密码登录系统，获取访问令牌和刷新令牌",
            responses = {
                    @ApiResponse(responseCode = "200", description = "登录成功",
                            content = @Content(schema = @Schema(implementation = DSResponse.class))),
                    @ApiResponse(responseCode = "401", description = "用户名或密码错误"),
                    @ApiResponse(responseCode = "403", description = "没有权限")
            }
    )
    public DSResponse login(@Valid @RequestBody LoginRequest request) {

        DSResponse dsResponse = new DSResponse();
        if (null == request) {
            dsResponse.setStatus(Status.FAILURE);
            return dsResponse;
        }
        try {
            JwtAuthenticationResponse jwtResponse =
                    authenticationService.login(new LoginRequest(request.getUsername(), request.getPassword()));
            dsResponse.setData(jwtResponse);
        } catch (AuthenticationException e) {
            dsResponse.setStatus(Status.FAILURE);
            dsResponse.setMessage(e.getMessage());
        }
        return dsResponse;
    }


    /**
     * 刷新令牌接口
     */
// 2. 在AuthController中使用DTO接收
    @PostMapping("/refresh")
    public DSResponse refreshToken(@RequestBody RefreshTokenRequest request) {
        DSResponse dsResponse = new DSResponse();
        dsResponse.setStatus(Status.SUCCESS);
        dsResponse.setData(authenticationService.refreshToken(request.getRefreshToken()));
        return dsResponse;
    }


    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        authenticationService.logout();
        return ResponseEntity.noContent().build();
    }

}
