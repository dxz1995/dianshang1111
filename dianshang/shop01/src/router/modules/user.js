// 用户端（C 端）路由 —— 文档 4.3
const UserLayout = () => import('../../layouts/UserLayout.vue')

export default [
  {
    path: '/user',
    component: UserLayout,
    meta: { title: '商城', role: 'ROLE_USER' },
    children: [
      { path: '', name: 'user-home', component: () => import('../../views/user/HomeView.vue'), meta: { title: '首页' } },
      { path: 'product/:id', name: 'user-product', component: () => import('../../views/user/ProductDetailView.vue'), meta: { title: '商品详情' } },
      { path: 'search', name: 'user-search', component: () => import('../../views/user/SearchView.vue'), meta: { title: '搜索结果' } },
      { path: 'cart', name: 'user-cart', component: () => import('../../views/user/CartView.vue'), meta: { title: '购物车' } },
      { path: 'orders', name: 'user-orders', component: () => import('../../views/user/OrderView.vue'), meta: { title: '我的订单' } },
      { path: 'address', name: 'user-address', component: () => import('../../views/user/AddressView.vue'), meta: { title: '收货地址' } },
      { path: 'logistics/:id', name: 'user-logistics', component: () => import('../../views/user/LogisticsView.vue'), meta: { title: '物流详情' } },
      { path: 'messages', name: 'user-messages', component: () => import('../../views/user/MessageCenterView.vue'), meta: { title: '消息中心' } }
    ]
  }
]
