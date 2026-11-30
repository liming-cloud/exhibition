package cn.exhibition.admin.auth;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 管理员账号与令牌密钥，来自服务器 .env；缺失或格式不对时启动失败
 *
 * @param username     管理员用户名（ADMIN_USERNAME）
 * @param passwordHash 密码的 BCrypt 哈希（ADMIN_PASSWORD_HASH）
 * @param secret       令牌签名密钥（AUTH_SECRET），换密钥即所有令牌失效
 */
@ConfigurationProperties("auth")
public record AuthProperties(String username, String passwordHash, String secret) {

    private static final String HOW_TO = "，生成方法见 deploy/README.md";

    public AuthProperties {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("缺少配置 ADMIN_USERNAME（后台管理员用户名）");
        }
        if (passwordHash == null || !passwordHash.matches("\\$2[abxy]?\\$\\d{2}\\$.{53}")) {
            throw new IllegalArgumentException("缺少配置 ADMIN_PASSWORD_HASH，或它不是 BCrypt 哈希" + HOW_TO);
        }
        if (secret == null || secret.length() < 32) {
            throw new IllegalArgumentException("缺少配置 AUTH_SECRET，或它短于 32 个字符" + HOW_TO);
        }
    }
}
