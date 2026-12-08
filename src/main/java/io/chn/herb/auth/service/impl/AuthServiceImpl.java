package io.chn.herb.auth.service.impl;

import io.chn.herb.auth.dto.PasswordLoginDTO;
import io.chn.herb.auth.dto.RegisterDTO;
import io.chn.herb.auth.dto.SmsLoginDTO;
import io.chn.herb.auth.dto.SmsSendDTO;
import io.chn.herb.auth.manager.SessionManager;
import io.chn.herb.auth.manager.SmsCodeManager;
import io.chn.herb.auth.mapper.SysAccountMapper;
import io.chn.herb.auth.mapper.UserProfileMapper;
import io.chn.herb.auth.service.AuthService;
import io.chn.herb.auth.vo.LoginVO;
import io.chn.herb.auth.vo.SmsSendVO;
import io.chn.herb.auth.vo.UserInfoVO;
import io.chn.herb.common.props.HerbalProperties;
import io.chn.herb.member.mapper.MemberMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysAccountMapper sysAccountMapper;
    private final UserProfileMapper userProfileMapper;
    private final MemberMapper memberMapper;
    private final StringRedisTemplate stringRedisTemplate;
    private final SmsCodeManager smsCodeManager;
    private final SessionManager sessionManager;
    private final PasswordEncoder passwordEncoder;
    private final HerbalProperties properties;

    @Override
    public void register(RegisterDTO dto) {
    }

    @Override
    public LoginVO loginByPassword(PasswordLoginDTO dto) {
        return null;
    }

    @Override
    public LoginVO loginBySms(SmsLoginDTO dto) {
        return null;
    }

    @Override
    public SmsSendVO sendSms(SmsSendDTO dto) {
        return null;
    }

    @Override
    public void logout() {

    }

    @Override
    public UserInfoVO currentUser() {
        return null;
    }
}
