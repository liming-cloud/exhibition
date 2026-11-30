package cn.exhibition.admin.auth;

import cn.exhibition.admin.controller.AuthController;
import cn.exhibition.admin.domain.entity.AdminAccountPo;
import cn.exhibition.admin.mapper.AdminAccountMapper;
import cn.exhibition.admin.service.impl.AuthServiceImpl;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@Import({AuthServiceImpl.class, LoginAttempts.class})
class AuthControllerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private AuthTokens tokens;

    @Autowired
    private AuthProperties properties;

    @MockitoBean
    private AdminAccountMapper accountMapper;

    /**
     * 模拟 admin_account 表里的那一行；每个测试从 .env 的初始密码、版本 0 开始
     */
    private AdminAccountPo row;

    @BeforeEach
    void resetAccount() {
        row = new AdminAccountPo();
        row.setUsername(properties.username());
        row.setPasswordHash(properties.passwordHash());
        row.setTokenVersion(0);
        tokens.setVersion(0);
        when(accountMapper.selectById(any())).thenAnswer(invocation -> copy(row));
        when(accountMapper.updateById(any(AdminAccountPo.class))).thenAnswer(invocation -> {
            row = copy(invocation.getArgument(0));
            return 1;
        });
    }

    @Test
    void login_returnsValidToken() throws Exception {
        long before = System.currentTimeMillis();
        String body = login("1.1.1.1", "admin", "test-password")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andReturn().getResponse().getContentAsString();

        String token = JsonPath.read(body, "$.data.token");
        long expiresAt = JsonPath.<Number>read(body, "$.data.expiresAt").longValue();
        assertThat(tokens.isValid(token)).isTrue();
        // 12 小时有效（令牌时间精确到秒）
        assertThat(expiresAt).isBetween(before + 12 * 3600_000L - 1000, System.currentTimeMillis() + 12 * 3600_000L);
    }

    @Test
    void login_wrongPasswordOrUser_is401() throws Exception {
        expectFail(login("2.2.2.2", "admin", "wrong"), 401, "用户名或密码错误");
        expectFail(login("2.2.2.2", "root", "test-password"), 401, "用户名或密码错误");
    }

    @Test
    void login_blankFields_is400() throws Exception {
        expectFail(login("3.3.3.3", "admin", ""), 400, "请输入密码");
    }

    @Test
    void login_locksIpAfterFiveFailures() throws Exception {
        for (int i = 0; i < 5; i++) {
            login("4.4.4.4", "admin", "wrong").andExpect(status().isUnauthorized());
        }
        // 锁定期间密码正确也不能登录，其他 IP 不受影响
        expectFail(login("4.4.4.4", "admin", "test-password"), 429, "登录失败次数过多，请 15 分钟后再试");
        login("5.5.5.5", "admin", "test-password").andExpect(status().isOk());
    }

    @Test
    void login_successResetsFailureCount() throws Exception {
        for (int i = 0; i < 4; i++) {
            login("6.6.6.6", "admin", "wrong").andExpect(status().isUnauthorized());
        }
        login("6.6.6.6", "admin", "test-password").andExpect(status().isOk());
        login("6.6.6.6", "admin", "wrong").andExpect(status().isUnauthorized());
        login("6.6.6.6", "admin", "test-password").andExpect(status().isOk());
    }

    @Test
    void changePassword_invalidatesOldTokensAndPassword() throws Exception {
        String token = token("7.7.7.7", "test-password");

        changePassword("7.7.7.7", token, "test-password", "new-password-1")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        // 包括当前设备在内，之前的令牌全部失效
        assertThat(tokens.isValid(token)).isFalse();
        expectFail(changePassword("7.7.7.7", token, "new-password-1", "new-password-2"), 401, "请先登录");
        // 新密码能登录，旧密码不能
        expectFail(login("7.7.7.7", "admin", "test-password"), 401, "用户名或密码错误");
        assertThat(tokens.isValid(token("7.7.7.7", "new-password-1"))).isTrue();
        assertThat(row.getTokenVersion()).isEqualTo(1);
    }

    @Test
    void changePassword_wrongOldPassword_is400AndCountsAsLoginFailure() throws Exception {
        String token = token("8.8.8.8", "test-password");
        for (int i = 0; i < 5; i++) {
            expectFail(changePassword("8.8.8.8", token, "wrong-password", "new-password-1"), 400, "旧密码错误");
        }
        // 同一 IP 改密码和登录共用失败次数
        expectFail(changePassword("8.8.8.8", token, "test-password", "new-password-1"), 429, "登录失败次数过多，请 15 分钟后再试");
        expectFail(login("8.8.8.8", "admin", "test-password"), 429, "登录失败次数过多，请 15 分钟后再试");
        assertThat(row.getTokenVersion()).isZero();
        assertThat(tokens.isValid(token)).isTrue();
    }

    @Test
    void changePassword_invalidNewPassword_is400() throws Exception {
        String token = token("9.9.9.9", "test-password");
        expectFail(changePassword("9.9.9.9", token, "test-password", "short"), 400, "新密码至少 8 位");
        expectFail(changePassword("9.9.9.9", token, "test-password", "test-password"), 400, "新密码不能与旧密码相同");
        assertThat(row.getTokenVersion()).isZero();
        assertThat(tokens.isValid(token)).isTrue();
    }

    @Test
    void changePassword_withoutToken_is401() throws Exception {
        expectFail(mvc.perform(put("/auth/password").contentType(MediaType.APPLICATION_JSON)
                .content("{\"oldPassword\":\"test-password\",\"newPassword\":\"new-password-1\"}")), 401, "请先登录");
        assertThat(row.getTokenVersion()).isZero();
    }

    private String token(String ip, String password) throws Exception {
        String body = login(ip, "admin", password).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.data.token");
    }

    private ResultActions changePassword(String ip, String token, String oldPassword, String newPassword) throws Exception {
        return mvc.perform(put("/auth/password").header("X-Real-IP", ip).header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"oldPassword\":\"" + oldPassword + "\",\"newPassword\":\"" + newPassword + "\"}"));
    }

    private static AdminAccountPo copy(AdminAccountPo source) {
        AdminAccountPo target = new AdminAccountPo();
        BeanUtils.copyProperties(source, target);
        return target;
    }

    private ResultActions login(String ip, String username, String password) throws Exception {
        return mvc.perform(post("/auth/login").header("X-Real-IP", ip).contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"));
    }

    private static void expectFail(ResultActions result, int code, String msg) throws Exception {
        result.andExpect(status().is(code))
                .andExpect(jsonPath("$.code").value(code))
                .andExpect(jsonPath("$.msg").value(msg));
    }
}
