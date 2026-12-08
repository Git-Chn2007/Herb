package io.chn.herb.auth.controller;

import io.chn.herb.auth.dto.PasswordLoginDTO;
import io.chn.herb.auth.dto.RegisterDTO;
import io.chn.herb.auth.dto.SmsLoginDTO;
import io.chn.herb.auth.dto.SmsSendDTO;
import io.chn.herb.auth.service.AuthService;
import io.chn.herb.auth.vo.LoginVO;
import io.chn.herb.auth.vo.SmsSendVO;
import io.chn.herb.auth.vo.UserInfoVO;
import io.chn.herb.common.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterDTO dto) {
        authService.register(dto);
        return Result.success();
    }

    @PostMapping("/login/password")
    public Result<LoginVO> loginByPassword(@Valid @RequestBody PasswordLoginDTO dto) {
        return Result.success(authService.loginByPassword(dto));
    }

    @PostMapping("/sms/send")
    public Result<SmsSendVO> sendSms(@Valid @RequestBody SmsSendDTO dto) {
        return Result.success(authService.sendSms(dto));
    }

    @PostMapping("/login/sms")
    public Result<LoginVO> loginBySms(@Valid @RequestBody SmsLoginDTO dto) {
        return Result.success(authService.loginBySms(dto));
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        authService.logout();
        return Result.success();
    }

    @GetMapping("/me")
    public Result<UserInfoVO> me() {
        return Result.success(authService.currentUser());
    }

}
