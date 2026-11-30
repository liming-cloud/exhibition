package cn.exhibition.admin.domain.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 后台管理员账号；用户名取 .env 的 ADMIN_USERNAME，表里没有记录时用 .env 的密码哈希初始化
 */
@Data
@TableName(value = "admin_account")
public class AdminAccountPo {
    @TableId(value = "username", type = IdType.INPUT)
    private String username;

    /**
     * 密码的 BCrypt 哈希
     */
    @TableField(value = "password_hash")
    private String passwordHash;

    /**
     * 令牌版本，改密码时加 1，旧令牌随之失效
     */
    @TableField(value = "token_version")
    private Integer tokenVersion;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
