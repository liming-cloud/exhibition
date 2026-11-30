package cn.exhibition.admin.domain.vo;

/**
 * 登录结果
 *
 * @param token     放在请求头 Authorization: Bearer 后面
 * @param expiresAt 过期时间（毫秒时间戳）
 */
public record LoginVo(String token, long expiresAt) {
}
