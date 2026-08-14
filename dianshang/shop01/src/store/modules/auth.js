/**
 * 认证状态 —— 登录态的唯一可信源（持久化到 localStorage，刷新不丢失）。
 */
import {
  setToken, setRole, setUserInfo, clearAuth, getToken, getRole, getUserInfo
} from '../../utils/auth'
import { ROLE } from '../../utils/constants'

export default {
  namespaced: true,
  state: () => ({
    token: getToken(),
    role: getRole(),
    userInfo: getUserInfo()
  }),
  getters: {
    isLoggedIn: (s) => !!s.token,
    isUser: (s) => s.role === ROLE.USER,
    isMerchant: (s) => s.role === ROLE.MERCHANT,
    isAdmin: (s) => s.role === ROLE.ADMIN,
    isSupport: (s) => s.role === ROLE.SUPPORT,
    displayName: (s) => {
      if (!s.userInfo) return ''
      return s.userInfo.nickname || s.userInfo.shopName || s.userInfo.name || s.userInfo.phone || ''
    }
  },
  mutations: {
    SET_AUTH(state, { token, role, userInfo }) {
      state.token = token
      state.role = role
      state.userInfo = userInfo
    },
    CLEAR_AUTH(state) {
      state.token = ''
      state.role = ''
      state.userInfo = null
    }
  },
  actions: {
    // 登录成功后写入凭证
    setAuth({ commit }, payload) {
      setToken(payload.token)
      setRole(payload.role)
      setUserInfo(payload.userInfo)
      commit('SET_AUTH', payload)
    },
    // 退出登录
    logout({ commit }) {
      clearAuth()
      commit('CLEAR_AUTH')
    }
  }
}
