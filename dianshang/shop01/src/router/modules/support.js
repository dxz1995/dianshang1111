// 客服端路由 —— 文档 4.5
const SupportLayout = () => import('../../layouts/SupportLayout.vue')

export default [
  {
    path: '/support',
    component: SupportLayout,
    meta: { title: '客服工作台', role: 'ROLE_SUPPORT' },
    children: [
      { path: '', redirect: '/support/workbench' },
      { path: 'workbench', name: 'support-workbench', component: () => import('../../views/support/WorkbenchView.vue'), meta: { title: '会话工作台' } }
    ]
  }
]
