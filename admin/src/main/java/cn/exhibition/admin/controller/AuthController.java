package cn.exhibition.admin.controller;

import cn.exhibition.admin.auth.PublicApi;
import cn.exhibition.admin.domain.R;
import cn.exhibition.admin.domain.dto.LoginDto;
import cn.exhibition.admin.domain.vo.LoginVo;
import cn.exhibition.admin.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 后台登录
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PublicApi
    @PostMapping("/login")
    public R<LoginVo> login(@Valid @RequestBody LoginDto dto, HttpServletRequest request) {
        return R.ok(authService.login(dto, clientIp(request)));
    }

    /**
     * nginx 用 $remote_addr 覆盖写入 X-Real-IP，后端端口不对外开放，所以可以信任；本机直连时没有这个头
     */
    private static String clientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Real-IP");
        return ip != null && !ip.isBlank() ? ip : request.getRemoteAddr();
    }
}
