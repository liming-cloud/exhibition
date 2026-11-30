package cn.exhibition.admin.auth;

import cn.exhibition.admin.exception.ServiceException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 登录校验：除 {@link PublicApi} 标记的接口外，请求头都要带 Authorization: Bearer 有效令牌，否则返回 401
 */
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private static final String BEARER = "Bearer ";

    private final AuthTokens tokens;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (handler instanceof HandlerMethod method && method.hasMethodAnnotation(PublicApi.class)) {
            return true;
        }
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header != null && header.startsWith(BEARER) && tokens.isValid(header.substring(BEARER.length()))) {
            return true;
        }
        throw new ServiceException("请先登录", HttpStatus.UNAUTHORIZED.value());
    }
}
