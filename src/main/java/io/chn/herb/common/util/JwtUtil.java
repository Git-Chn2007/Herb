package io.chn.herb.common.util;

import io.chn.herb.common.BusinessException;
import io.chn.herb.common.StatusCode;
import io.chn.herb.common.props.HerbalProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

@Component
@RequiredArgsConstructor
public class JwtUtil {
    private final HerbalProperties properties;
    private SecretKey key() {
        return Keys.hmacShaKeyFor(properties.getJwt().getSecret().getBytes(StandardCharsets.UTF_8));
    }

    public String generate(long accountId, String role, String jti) {
        Instant now = Instant.now();
        Instant exp = now.plusSeconds(properties.getJwt().getTtlSeconds());

        // create token
        return Jwts.builder()
                .issuer(properties.getJwt().getIssuer())  // 签名颁发者
                .subject(String.valueOf(accountId))  // 用户唯一标识
                .id(jti)  // token唯一标识
                .claim("accountId", accountId)  // 载荷
                .claim("role", role)
                .issuedAt(Date.from(now))  // 创建时间戳
                .expiration(Date.from(exp)) // 截止时间戳
                .signWith(key(), Jwts.SIG.HS256)  // 签名加密
                .compact();  // 压缩格式化
    }

    public Claims parse(String token) {
        try {
            return Jwts.parser() // 获取解析器构造者
                    .verifyWith(key()) // 设置验证签名的密钥
                    .requireIssuer(properties.getJwt().getIssuer()) // 强制校验签发者
                    .build() // 生成解析器实例
                    .parseSignedClaims(token) // 解析过程
                    .getPayload(); // 获取载荷
        } catch (ExpiredJwtException e) {
            // token过期处理
            throw new BusinessException(StatusCode.TOKEN_EXPIRED);
        } catch (Exception e) {
            throw new BusinessException(StatusCode.TOKEN_INVALID);
        }
    }

    public long getTtlSeconds() {
        return properties.getJwt().getTtlSeconds();
    }
}
