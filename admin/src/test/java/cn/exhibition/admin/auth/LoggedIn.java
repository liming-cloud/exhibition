package cn.exhibition.admin.auth;

import org.springframework.boot.test.autoconfigure.web.servlet.MockMvcBuilderCustomizer;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpHeaders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

/**
 * 测试配置：MockMvc 的每个请求默认带上有效的登录令牌，用于测试需要登录的接口本身的行为
 */
@TestConfiguration
public class LoggedIn {

    @Bean
    MockMvcBuilderCustomizer bearerToken(AuthTokens tokens) {
        return builder -> builder.defaultRequest(get("/").header(HttpHeaders.AUTHORIZATION, "Bearer " + tokens.issue().token()));
    }
}
