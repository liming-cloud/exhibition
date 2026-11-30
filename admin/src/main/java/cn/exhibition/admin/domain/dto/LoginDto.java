package cn.exhibition.admin.domain.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 后台登录请求
 */
@Data
public class LoginDto {

    @NotBlank(message = "请输入用户名")
    private String username;

    @NotBlank(message = "请输入密码")
    private String password;
}
