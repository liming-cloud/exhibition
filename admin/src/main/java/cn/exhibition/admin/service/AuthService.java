package cn.exhibition.admin.service;

import cn.exhibition.admin.domain.dto.ChangePasswordDto;
import cn.exhibition.admin.domain.dto.LoginDto;
import cn.exhibition.admin.domain.vo.LoginVo;

/**
 * 后台登录服务
 */
public interface AuthService {

    /**
     * 校验管理员账号并签发令牌；账号错误返回 401，同一 IP 失败过多返回 429
     *
     * @param ip 客户端 IP，用于登录失败限制
     */
    LoginVo login(LoginDto dto, String ip);

    /**
     * 修改密码，成功后所有已签发的令牌失效；旧密码错误返回 400，并计入登录失败次数
     *
     * @param ip 客户端 IP，用于登录失败限制
     */
    void changePassword(ChangePasswordDto dto, String ip);
}
