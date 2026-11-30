package cn.exhibition.admin.auth;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.time.Clock;

/**
 * 后台登录：所有接口默认需要登录，免登录的接口用 {@link PublicApi} 标记
 */
@Configuration
@EnableConfigurationProperties(AuthProperties.class)
@RequiredArgsConstructor
public class AuthConfig implements WebMvcConfigurer {

    private final AuthProperties properties;

    @Bean
    public AuthTokens authTokens() {
        return new AuthTokens(properties, Clock.systemDefaultZone());
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // /error 是 Spring 内部转发的错误页，原请求已经过校验
        registry.addInterceptor(new AuthInterceptor(authTokens())).excludePathPatterns("/error");
    }
}
