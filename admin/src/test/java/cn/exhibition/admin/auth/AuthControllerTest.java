package cn.exhibition.admin.auth;

import cn.exhibition.admin.controller.AuthController;
import cn.exhibition.admin.service.impl.AuthServiceImpl;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@Import({AuthServiceImpl.class, LoginAttempts.class})
class AuthControllerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private AuthTokens tokens;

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
