// 管理后台路由 —— 文档 4.4
const AdminLayout = () => import('../../layouts/AdminLayout.vue')

export default [
  {
    path: '/admin',
    component: AdminLayout,
    meta: { title: '管理后台', role: 'ROLE_ADMIN' },
    children: [
      { path: '', redirect: '/admin/dashboard' },
      { path: 'dashboard', name: 'admin-dashboard', component: () => import('../../views/admin/DashboardView.vue'), meta: { title: '数据概览' } },
      { path: 'audit', name: 'admin-audit', component: () => import('../../views/admin/AuditView.vue'), meta: { title: '商品审核' } },
      { path: 'logistics', name: 'admin-logistics', component: () => import('../../views/admin/LogisticsView.vue'), meta: { title: '物流监控' } },
      { path: 'platform', name: 'admin-platform', component: () => import('../../views/admin/PlatformView.vue'), meta: { title: '平台管理' } }
    ]
  }
]
