package io.chn.herb.auth.service;

import io.chn.herb.auth.dto.PasswordLoginDTO;
import io.chn.herb.auth.dto.RegisterDTO;
import io.chn.herb.auth.dto.SmsLoginDTO;
import io.chn.herb.auth.dto.SmsSendDTO;
import io.chn.herb.auth.vo.LoginVO;
import io.chn.herb.auth.vo.SmsSendVO;
import io.chn.herb.auth.vo.UserInfoVO;
import jakarta.validation.Valid;


public interface AuthService {

    void register( RegisterDTO dto);

    LoginVO loginByPassword(PasswordLoginDTO dto);

    LoginVO loginBySms(SmsLoginDTO dto);

    SmsSendVO sendSms(@Valid SmsSendDTO dto);

    void logout();

    UserInfoVO currentUser();

}
