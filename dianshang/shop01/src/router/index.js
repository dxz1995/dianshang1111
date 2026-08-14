import { createRouter, createWebHistory } from 'vue-router'
import { getRole } from '../utils/auth'
import userRoutes from './modules/user'
import merchantRoutes from './modules/merchant'
import adminRoutes from './modules/admin'
import supportRoutes from './modules/support'

const routes = [
  { path: '/', redirect: '/user' },
  // 登录页（文档 2.3：用户/商家双板块）
  { path: '/login', name: 'login', component: () => import('../views/LoginView.vue'), meta: { public: true } },
  // 管理员 / 客服独立后台入口（文档 2.3：不暴露在 C 端登录页）
  { path: '/admin/login', name: 'admin-login', component: () => import('../views/admin/AdminLoginView.vue'), meta: { public: true } },
  { path: '/support/login', name: 'support-login', component: () => import('../views/support/SupportLoginView.vue'), meta: { public: true } },
  ...userRoutes,
  ...merchantRoutes,
  ...adminRoutes,
  ...supportRoutes,
  { path: '/:pathMatch(.*)*', name: 'not-found', component: () => import('../views/NotFoundView.vue'), meta: { public: true } }
]

const router = createRouter({
  history: createWebHistory(process.env.BASE_URL),
  routes,
  scrollBehavior() {
    return { top: 0 }
  }
})

function roleToHome(role) {
  if (role === 'ROLE_MERCHANT') return '/merchant'
  if (role === 'ROLE_ADMIN') return '/admin'
  if (role === 'ROLE_SUPPORT') return '/support'
  return '/user'
}
function roleToLogin(role) {
  if (role === 'ROLE_ADMIN') return '/admin/login'
  if (role === 'ROLE_SUPPORT') return '/support/login'
  return '/login'
}

// 全局前置守卫：角色校验
router.beforeEach((to) => {
  const role = getRole()
  // 公开页面直接放行
  if (to.meta.public) return true
  // 未登录 -> 跳转对应登录页
  if (!role) return roleToLogin(to.meta.role)
  // 角色不匹配 -> 回到自己端首页
  if (to.meta.role && to.meta.role !== role) return roleToHome(role)
  return true
})

router.afterEach((to) => {
  if (to.meta && to.meta.title) {
    document.title = to.meta.title + ' · 优品商城'
  }
})

export default router
