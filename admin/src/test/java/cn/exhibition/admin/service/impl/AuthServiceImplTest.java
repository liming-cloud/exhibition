package cn.exhibition.admin.service.impl;

import cn.exhibition.admin.auth.AuthProperties;
import cn.exhibition.admin.auth.AuthTokens;
import cn.exhibition.admin.auth.LoginAttempts;
import cn.exhibition.admin.domain.dto.LoginDto;
import cn.exhibition.admin.domain.entity.AdminAccountPo;
import cn.exhibition.admin.mapper.AdminAccountMapper;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.jdbc.BadSqlGrammarException;

import java.sql.SQLException;
import java.time.Clock;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 启动时初始化管理员账号
 */
class AuthServiceImplTest {

    private static final String ENV_HASH = "$2a$10$l2oHmd70cmMDEyQUWblPS.tsa3Jn7NZKSaOaVaP.GqMF1chyQWcFa";

    private final AuthProperties properties = new AuthProperties("admin", ENV_HASH, "test-secret-0123456789abcdefghijklmnop");

    private final AuthTokens tokens = new AuthTokens(properties, Clock.systemDefaultZone());

    private final AdminAccountMapper mapper = mock(AdminAccountMapper.class);

    private final AuthServiceImpl service = new AuthServiceImpl(properties, tokens, new LoginAttempts(), mapper);

    @Test
    void init_emptyTable_insertsEnvPassword() {
        service.init();

        ArgumentCaptor<AdminAccountPo> inserted = ArgumentCaptor.forClass(AdminAccountPo.class);
        verify(mapper).insert(inserted.capture());
        assertThat(inserted.getValue().getUsername()).isEqualTo("admin");
        assertThat(inserted.getValue().getPasswordHash()).isEqualTo(ENV_HASH);
        assertThat(inserted.getValue().getTokenVersion()).isZero();
        assertThat(tokens.isValid(tokens.issue().token())).isTrue();
    }

    @Test
    void init_existingAccount_usesItsVersion() {
        String oldToken = tokens.issue().token();
        AdminAccountPo account = new AdminAccountPo();
        account.setUsername("admin");
        account.setPasswordHash("$2a$10$changedchangedchangedchangedchangedchangedchangedcha");
        account.setTokenVersion(3);
        when(mapper.selectById("admin")).thenReturn(account);

        service.init();

        verify(mapper, never()).insert(any(AdminAccountPo.class));
        // 重启后，改密码前签发的令牌仍然无效
        assertThat(tokens.isValid(oldToken)).isFalse();
        assertThat(tokens.isValid(tokens.issue().token())).isTrue();
    }

    @Test
    void init_tableMissing_startsAndInitializesOnLogin() {
        // 新装的空库：启动时还没执行迁移 003，执行后再登录
        when(mapper.selectById("admin"))
                .thenThrow(new BadSqlGrammarException("selectById", "SELECT", new SQLException("Table 'admin_account' doesn't exist")))
                .thenReturn(null);

        service.init();

        LoginDto dto = new LoginDto();
        dto.setUsername("admin");
        dto.setPassword("test-password");
        String token = service.login(dto, "1.1.1.1").token();
        verify(mapper).insert(any(AdminAccountPo.class));
        assertThat(tokens.isValid(token)).isTrue();
    }
}
