package cn.exhibition.admin.auth;

import cn.exhibition.admin.domain.vo.LoginVo;
import cn.hutool.jwt.JWT;
import cn.hutool.jwt.JWTPayload;
import cn.hutool.jwt.JWTValidator;
import cn.hutool.jwt.signers.JWTSigner;
import cn.hutool.jwt.signers.JWTSignerUtil;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

/**
 * 签发与校验后台登录令牌（HS256 签名的 JWT，12 小时有效）
 */
public class AuthTokens {

    static final Duration TTL = Duration.ofHours(12);

    private final JWTSigner signer;

    private final String username;

    private final Clock clock;

    public AuthTokens(AuthProperties properties, Clock clock) {
        this.signer = JWTSignerUtil.hs256(properties.secret().getBytes(StandardCharsets.UTF_8));
        this.username = properties.username();
        this.clock = clock;
    }

    public LoginVo issue() {
        // JWT 里的时间精确到秒
        Instant now = clock.instant().truncatedTo(ChronoUnit.SECONDS);
        Instant expiresAt = now.plus(TTL);
        String token = JWT.create()
                .setSubject(username)
                .setIssuedAt(Date.from(now))
                .setExpiresAt(Date.from(expiresAt))
                .sign(signer);
        return new LoginVo(token, expiresAt.toEpochMilli());
    }

    /**
     * 签名、算法、有效期都正确，且签发给当前管理员（改用户名后旧令牌失效）
     */
    public boolean isValid(String token) {
        try {
            JWT jwt = JWT.of(token);
            JWTValidator.of(jwt).validateAlgorithm(signer).validateDate(Date.from(clock.instant()));
            return jwt.getPayload(JWTPayload.EXPIRES_AT) != null && username.equals(jwt.getPayload(JWTPayload.SUBJECT));
        } catch (RuntimeException e) {
            return false;
        }
    }
}
