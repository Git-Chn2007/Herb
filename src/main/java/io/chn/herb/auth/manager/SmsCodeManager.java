package io.chn.herb.auth.manager;

import io.chn.herb.auth.common.SmsLoginResult;
import io.chn.herb.auth.common.SmsSendResult;
import io.chn.herb.common.BusinessException;
import io.chn.herb.common.constant.RedisKeys;
import io.chn.herb.common.props.HerbalProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;

import java.util.List;

/**
* 短信验证码相关操作管理类
 * 脚本参数拼装 + 返回码翻译 不做业务决策
 * 由于在发送以及校验的方法逻辑中 如果lua返回值判断为错误 直接抛出业务异常 故方法不用返回值
* */
@Slf4j
@Component
public class SmsCodeManager {

    private final HerbalProperties properties;
    private final StringRedisTemplate stringRedisTemplate;
    private final RedisScript<Long> sendSmsScript;
    private final RedisScript<Long> loginSmsScript;

    public SmsCodeManager(HerbalProperties properties,
                          StringRedisTemplate stringRedisTemplate,
                          @Qualifier("sendSmsScript") RedisScript<Long> sendSmsScript,
                          @Qualifier("loginSmsScript") RedisScript<Long> loginSmsScript) {
        this.properties = properties;
        this.stringRedisTemplate = stringRedisTemplate;
        this.sendSmsScript = sendSmsScript;
        this.loginSmsScript = loginSmsScript;
    }

    public void send(String ip, String phone, String code) {

        // 组装keys
        List<String> keys = List.of(
                RedisKeys.Auth.SMS_IP_MIN + ip,
                RedisKeys.Auth.SMS_IP_BLACK + ip,
                RedisKeys.Auth.SMS_COOLING + phone,
                RedisKeys.Auth.SMS_CODE + phone,
                RedisKeys.Auth.SMS_ERROR + phone,
                RedisKeys.Auth.SMS_PHONE_HOUR + phone,
                RedisKeys.Auth.SMS_PHONE_DAY + phone,
                RedisKeys.Auth.SMS_PHONE_BLACK + phone
        );

        // 组装argv 由于lua中的argv都是字符串类型 所以这里全部转为String
        Object[] args = {
                String.valueOf(code),
                String.valueOf(properties.getSms().getIpLimitPerMinute()),
                String.valueOf(properties.getSms().getCodeExpireSeconds()),
                String.valueOf(properties.getSms().getPhoneLimitPerHour()),
                String.valueOf(properties.getSms().getPhoneLimitPerDay())
        };

        Long result = stringRedisTemplate.execute(sendSmsScript, keys, args);
        // 交给lua映射类处理结果
        SmsSendResult sendResult = SmsSendResult.from(result);
        if (sendResult != SmsSendResult.SUCCESS) {
            throw new BusinessException(sendResult.getStatusCode(), sendResult.getMessage());
        }
    }
    public void verify(String ip, String phone, String code) {
        List<String> keys = List.of(
                RedisKeys.Auth.SMS_ERROR + phone,
                RedisKeys.Auth.SMS_CODE + phone,
                RedisKeys.Auth.SMS_COOLING + phone,
                RedisKeys.Auth.SMS_IP_MIN + ip,
                RedisKeys.Auth.SMS_IP_BLACK + ip
        );
        Object[] args = {String.valueOf(code), String.valueOf(properties.getSms().getIpLimitPerMinute())};
        Long result = stringRedisTemplate.execute(loginSmsScript, keys, args);
        SmsLoginResult loginResult = SmsLoginResult.from(result);
        if (loginResult != SmsLoginResult.SUCCESS) {
            throw new BusinessException(loginResult.getStatusCode(), loginResult.getMessage());
        }
    }
}
