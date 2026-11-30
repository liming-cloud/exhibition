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
 * 签发与校验后台登录令牌（HS256 签名的 JWT，12 小时有效）。
 * 令牌带上签发时的账号版本号，改密码后版本号加 1，之前签发的令牌全部失效
 */
public class AuthTokens {

    static final Duration TTL = Duration.ofHours(12);

    private static final String VERSION = "ver";

    private final JWTSigner signer;

    private final String username;

    private final Clock clock;

    /**
     * 当前账号版本号，启动或登录时从数据库读取，改密码时更新（单实例，缓存在内存）。
     * 读到之前是 -1，不认任何已签发的令牌
     */
    private volatile int version = -1;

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
                .setPayload(VERSION, version)
                .sign(signer);
        return new LoginVo(token, expiresAt.toEpochMilli());
    }

    /**
     * 签名、算法、有效期都正确，签发给当前管理员（改用户名后旧令牌失效），且版本号是当前版本（改密码后旧令牌失效）
     */
    public boolean isValid(String token) {
        try {
            JWT jwt = JWT.of(token);
            JWTValidator.of(jwt).validateAlgorithm(signer).validateDate(Date.from(clock.instant()));
            return jwt.getPayload(JWTPayload.EXPIRES_AT) != null && username.equals(jwt.getPayload(JWTPayload.SUBJECT))
                    && jwt.getPayload(VERSION) instanceof Number ver && ver.intValue() == version;
        } catch (RuntimeException e) {
            return false;
        }
    }

    public void setVersion(int version) {
        this.version = version;
    }
}
