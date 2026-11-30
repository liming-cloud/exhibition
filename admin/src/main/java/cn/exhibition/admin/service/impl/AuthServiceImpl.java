package cn.exhibition.admin.service.impl;

import cn.exhibition.admin.auth.AuthProperties;
import cn.exhibition.admin.auth.AuthTokens;
import cn.exhibition.admin.auth.LoginAttempts;
import cn.exhibition.admin.domain.dto.ChangePasswordDto;
import cn.exhibition.admin.domain.dto.LoginDto;
import cn.exhibition.admin.domain.entity.AdminAccountPo;
import cn.exhibition.admin.domain.vo.LoginVo;
import cn.exhibition.admin.exception.ServiceException;
import cn.exhibition.admin.mapper.AdminAccountMapper;
import cn.exhibition.admin.service.AuthService;
import cn.hutool.crypto.digest.BCrypt;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Duration;

/**
 * 后台登录服务实现：单个管理员账号，用户名来自 .env，密码哈希存数据库（表里没有记录时用 .env 的初始密码）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthProperties properties;

    private final AuthTokens tokens;

    private final LoginAttempts attempts;

    private final AdminAccountMapper accountMapper;

    /**
     * 启动时读取账号，没有就用 .env 的密码哈希写入；把账号版本号交给令牌校验。
     * 新装的空库还没有表（迁移在导入数据之后执行），这时照常启动，等登录时再读取
     */
    @PostConstruct
    void init() {
        try {
            tokens.setVersion(account().getTokenVersion());
        } catch (DataAccessException e) {
            log.warn("读取后台账号失败，执行 sql/migrations/003-admin-account.sql 后重新登录即可：{}", e.getMessage());
        }
    }

    @Override
    public LoginVo login(LoginDto dto, String ip) {
        checkLocked(ip);
        AdminAccountPo account = account();
        // 用户名错误时也做一次哈希比对，响应时间不暴露用户名是否正确
        boolean passwordOk = BCrypt.checkpw(dto.getPassword(), account.getPasswordHash());
        if (!passwordOk || !properties.username().equals(dto.getUsername())) {
            attempts.fail(ip);
            throw new ServiceException("用户名或密码错误", HttpStatus.UNAUTHORIZED.value());
        }
        attempts.succeed(ip);
        tokens.setVersion(account.getTokenVersion());
        return tokens.issue();
    }

    @Override
    public void changePassword(ChangePasswordDto dto, String ip) {
        checkLocked(ip);
        AdminAccountPo account = account();
        if (!BCrypt.checkpw(dto.getOldPassword(), account.getPasswordHash())) {
            attempts.fail(ip);
            throw new ServiceException("旧密码错误", HttpStatus.BAD_REQUEST.value());
        }
        attempts.succeed(ip);
        if (dto.getNewPassword().equals(dto.getOldPassword())) {
            throw new ServiceException("新密码不能与旧密码相同", HttpStatus.BAD_REQUEST.value());
        }
        int version = account.getTokenVersion() + 1;
        account.setPasswordHash(BCrypt.hashpw(dto.getNewPassword()));
        account.setTokenVersion(version);
        accountMapper.updateById(account);
        tokens.setVersion(version);
    }

    private void checkLocked(String ip) {
        Duration locked = attempts.lockRemaining(ip);
        if (!locked.isZero()) {
            long minutes = (locked.toSeconds() + 59) / 60;
            throw new ServiceException("登录失败次数过多，请 " + minutes + " 分钟后再试", HttpStatus.TOO_MANY_REQUESTS.value());
        }
    }

    private AdminAccountPo account() {
        AdminAccountPo account = accountMapper.selectById(properties.username());
        if (account == null) {
            account = new AdminAccountPo();
            account.setUsername(properties.username());
            account.setPasswordHash(properties.passwordHash());
            account.setTokenVersion(0);
            accountMapper.insert(account);
        }
        return account;
    }
}
