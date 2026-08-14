// 商家端路由 —— 文档 4.2
const MerchantLayout = () => import('../../layouts/MerchantLayout.vue')

export default [
  {
    path: '/merchant',
    component: MerchantLayout,
    meta: { title: '商家工作台', role: 'ROLE_MERCHANT' },
    children: [
      { path: '', redirect: '/merchant/dashboard' },
      { path: 'dashboard', name: 'merchant-dashboard', component: () => import('../../views/merchant/DashboardView.vue'), meta: { title: '工作台' } },
      { path: 'shop', name: 'merchant-shop', component: () => import('../../views/merchant/ShopSettingView.vue'), meta: { title: '店铺设置' } },
      { path: 'products', name: 'merchant-products', component: () => import('../../views/merchant/ProductManageView.vue'), meta: { title: '商品管理' } },
      { path: 'orders', name: 'merchant-orders', component: () => import('../../views/merchant/OrderManageView.vue'), meta: { title: '订单管理' } }
    ]
  }
]
