export const TOKEN_KEY = 'tlias_token'
export const LOGIN_INFO_KEY = 'tlias_login_info'

export function getToken() {
  return localStorage.getItem(TOKEN_KEY) || ''
}

export function setToken(token) {
  localStorage.setItem(TOKEN_KEY, token)
}

export function getLoginInfo() {
  try {
    return JSON.parse(localStorage.getItem(LOGIN_INFO_KEY) || 'null')
  } catch {
    return null
  }
}

export function setLoginInfo(info) {
  localStorage.setItem(LOGIN_INFO_KEY, JSON.stringify(info))
}

export function clearSession() {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(LOGIN_INFO_KEY)
}
