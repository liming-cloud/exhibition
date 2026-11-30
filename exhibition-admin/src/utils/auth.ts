// 后台登录令牌：后端签发，12 小时有效；过期后视为未登录
const TOKEN_KEY = 'token'
const EXPIRES_KEY = 'tokenExpiresAt'

export function getToken(): string | null {
  const token = localStorage.getItem(TOKEN_KEY)
  if (token && Date.now() < Number(localStorage.getItem(EXPIRES_KEY))) {
    return token
  }
  clearToken()
  return null
}

export function setToken(token: string, expiresAt: number) {
  localStorage.setItem(TOKEN_KEY, token)
  localStorage.setItem(EXPIRES_KEY, String(expiresAt))
}

export function clearToken() {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(EXPIRES_KEY)
}

/** 直接调用接口（el-upload、fetch）时带上的请求头 */
export function authHeaders(): Record<string, string> {
  const token = getToken()
  return token ? {Authorization: `Bearer ${token}`} : {}
}
