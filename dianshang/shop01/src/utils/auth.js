/**
 * 本地凭证存取 —— 登录态在浏览器端的唯一来源。
 * token / role / userInfo 三者配套保存，刷新页面后可凭此恢复 Vuex 状态。
 */
import { STORAGE_KEYS } from './constants'

export function getToken() {
  return localStorage.getItem(STORAGE_KEYS.TOKEN) || ''
}

export function setToken(token) {
  localStorage.setItem(STORAGE_KEYS.TOKEN, token)
}

export function getRole() {
  return localStorage.getItem(STORAGE_KEYS.ROLE) || ''
}

export function setRole(role) {
  localStorage.setItem(STORAGE_KEYS.ROLE, role)
}

export function getUserInfo() {
  const raw = localStorage.getItem(STORAGE_KEYS.USER_INFO)
  if (!raw) return null
  try {
    return JSON.parse(raw)
  } catch (e) {
    return null
  }
}

export function setUserInfo(info) {
  localStorage.setItem(STORAGE_KEYS.USER_INFO, JSON.stringify(info))
}

// 清空登录态（退出登录 / 登录失效）
export function clearAuth() {
  localStorage.removeItem(STORAGE_KEYS.TOKEN)
  localStorage.removeItem(STORAGE_KEYS.ROLE)
  localStorage.removeItem(STORAGE_KEYS.USER_INFO)
}

// 是否已登录（有 token 即视为已登录，真实项目应携带过期校验）
export function isLoggedIn() {
  return !!getToken()
}
