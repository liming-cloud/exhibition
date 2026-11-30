package cn.exhibition.admin.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 修改后台密码请求
 */
@Data
public class ChangePasswordDto {

    @NotBlank(message = "请输入旧密码")
    private String oldPassword;

    @NotBlank(message = "请输入新密码")
    @Size(min = 8, message = "新密码至少 8 位")
    private String newPassword;
}
