package cn.exhibition.admin.service.impl;

import cn.exhibition.admin.auth.AuthProperties;
import cn.exhibition.admin.auth.AuthTokens;
import cn.exhibition.admin.auth.LoginAttempts;
import cn.exhibition.admin.domain.dto.LoginDto;
import cn.exhibition.admin.domain.vo.LoginVo;
import cn.exhibition.admin.exception.ServiceException;
import cn.exhibition.admin.service.AuthService;
import cn.hutool.crypto.digest.BCrypt;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Duration;

/**
 * 后台登录服务实现：单个管理员账号，配置在服务器 .env
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthProperties properties;

    private final AuthTokens tokens;

    private final LoginAttempts attempts;

    @Override
    public LoginVo login(LoginDto dto, String ip) {
        Duration locked = attempts.lockRemaining(ip);
        if (!locked.isZero()) {
            long minutes = (locked.toSeconds() + 59) / 60;
            throw new ServiceException("登录失败次数过多，请 " + minutes + " 分钟后再试", HttpStatus.TOO_MANY_REQUESTS.value());
        }
        // 用户名错误时也做一次哈希比对，响应时间不暴露用户名是否正确
        boolean passwordOk = BCrypt.checkpw(dto.getPassword(), properties.passwordHash());
        if (!passwordOk || !properties.username().equals(dto.getUsername())) {
            attempts.fail(ip);
            throw new ServiceException("用户名或密码错误", HttpStatus.UNAUTHORIZED.value());
        }
        attempts.succeed(ip);
        return tokens.issue();
    }
}
