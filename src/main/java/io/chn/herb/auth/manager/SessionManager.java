package io.chn.herb.auth.manager;

import io.chn.herb.common.constant.RedisKeys;
import io.chn.herb.common.props.HerbalProperties;
import io.chn.herb.common.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
* redis与JWT联合 JWT负责自证身份 redis负责登录可控
 * 统一登录会话管理类
* */

@Slf4j
@Component
@RequiredArgsConstructor
public class SessionManager {

    private final StringRedisTemplate redisTemplate;
    private final JwtUtil jwtUtil;
    private final HerbalProperties properties;

    /**
    * 创建会话：先写redis 后写JWT
    * */
    public String createSession(long accountId, String role, String deviceId) {
        // 生成token唯一标识
        String jti = UUID.randomUUID().toString().replace("-", "");
        // 存入redis
        redisTemplate.opsForValue().set(RedisKeys.Auth.token(accountId, deviceId), jti, properties.getJwt().getTtlSeconds());
        // 生成token
        return jwtUtil.generate(accountId, role, jti);
    }

    /**
    * 校验会话
    * */
    public boolean verify(long accountId, String deviceId, String jti) {
        String cache = redisTemplate.opsForValue().get(RedisKeys.Auth.token(accountId, deviceId));
        return cache != null && cache.equals(jti);
    }

    /**
    * 删除会话
    * */
    public void revoke(long accountId, String deviceId) {
        redisTemplate.delete(RedisKeys.Auth.token(accountId, deviceId));
        log.info("会话已注销 accountId={} deviceId={}", accountId, deviceId);
    }

    public long ttlSecondes() {
        return properties.getJwt().getTtlSeconds();
    }
}
