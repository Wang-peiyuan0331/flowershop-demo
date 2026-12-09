const TOKEN_KEY = 'flower_token'
const PROFILE_KEY = 'flower_profile'

export function getToken() {
  return localStorage.getItem(TOKEN_KEY) || ''
}

export function setToken(token) {
  localStorage.setItem(TOKEN_KEY, token)
}

export function removeToken() {
  localStorage.removeItem(TOKEN_KEY)
}

/** 缓存一份用户信息，刷新页面时先用它渲染，再异步校验 */
export function getCachedProfile() {
  const raw = localStorage.getItem(PROFILE_KEY)
  if (!raw) return null
  try {
    return JSON.parse(raw)
  } catch {
    return null
  }
}

export function setCachedProfile(profile) {
  if (!profile) {
    localStorage.removeItem(PROFILE_KEY)
    return
  }
  localStorage.setItem(PROFILE_KEY, JSON.stringify(profile))
}

export function clearAuth() {
  removeToken()
  localStorage.removeItem(PROFILE_KEY)
}
