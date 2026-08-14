/**
 * 全局 UI 状态（侧边栏折叠等）。
 */
export default {
  namespaced: true,
  state: () => ({ sidebarCollapsed: false }),
  mutations: {
    TOGGLE_SIDEBAR(state) {
      state.sidebarCollapsed = !state.sidebarCollapsed
    }
  }
}
