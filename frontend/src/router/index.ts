/**
 * 路由：用户端（默认布局）+ 管理端（/admin 独立布局）
 * 守卫：需登录页面检查 Token，管理端检查 ADMIN 角色
 */
import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/login',
      name: 'login',
      component: () => import('@/views/user/LoginView.vue'),
      meta: { title: '登录' },
    },
    {
      path: '/register',
      name: 'register',
      component: () => import('@/views/user/RegisterView.vue'),
      meta: { title: '注册' },
    },
    {
      path: '/',
      component: () => import('@/layouts/UserLayout.vue'),
      children: [
        { path: '', name: 'home', component: () => import('@/views/user/HomeView.vue'), meta: { title: '首页' } },
        { path: 'product/:id', name: 'product-detail', component: () => import('@/views/user/ProductDetailView.vue'), meta: { title: '商品详情' } },
        { path: 'compare/:productId', name: 'compare', component: () => import('@/views/user/CompareView.vue'), meta: { title: '多平台比价' } },
        { path: 'cart', name: 'cart', component: () => import('@/views/user/CartView.vue'), meta: { title: '购物车', requiresAuth: true } },
        { path: 'orders', name: 'orders', component: () => import('@/views/user/OrderListView.vue'), meta: { title: '我的订单', requiresAuth: true } },
        { path: 'orders/:id', name: 'order-detail', component: () => import('@/views/user/OrderDetailView.vue'), meta: { title: '订单详情', requiresAuth: true } },
        { path: 'profile', name: 'profile', component: () => import('@/views/user/ProfileView.vue'), meta: { title: '个人中心', requiresAuth: true } },
        { path: 'notifications', name: 'notifications', component: () => import('@/views/user/NotificationView.vue'), meta: { title: '消息通知', requiresAuth: true } },
      ],
    },
    {
      path: '/admin/login',
      name: 'admin-login',
      component: () => import('@/views/admin/AdminLoginView.vue'),
      meta: { title: '后台登录' },
    },
    {
      path: '/admin',
      component: () => import('@/layouts/AdminLayout.vue'),
      meta: { requiresAdmin: true },
      children: [
        { path: '', redirect: '/admin/dashboard' },
        { path: 'dashboard', name: 'admin-dashboard', component: () => import('@/views/admin/DashboardView.vue'), meta: { title: '数据看板' } },
        { path: 'users', name: 'admin-users', component: () => import('@/views/admin/UserManageView.vue'), meta: { title: '用户管理' } },
        { path: 'products', name: 'admin-products', component: () => import('@/views/admin/ProductManageView.vue'), meta: { title: '商品管理' } },
        { path: 'categories', name: 'admin-categories', component: () => import('@/views/admin/CategoryManageView.vue'), meta: { title: '分类管理' } },
        { path: 'orders', name: 'admin-orders', component: () => import('@/views/admin/OrderManageView.vue'), meta: { title: '订单管理' } },
        { path: 'payments', name: 'admin-payments', component: () => import('@/views/admin/PaymentManageView.vue'), meta: { title: '支付记录' } },
        { path: 'platforms', name: 'admin-platforms', component: () => import('@/views/admin/PlatformManageView.vue'), meta: { title: '平台管理' } },
        { path: 'collect-tasks', name: 'admin-tasks', component: () => import('@/views/admin/CollectTaskView.vue'), meta: { title: '采集任务' } },
        { path: 'collect-logs', name: 'admin-logs', component: () => import('@/views/admin/CollectLogView.vue'), meta: { title: '采集日志' } },
      ],
    },
    { path: '/:pathMatch(.*)*', redirect: '/' },
  ],
  scrollBehavior() {
    return { top: 0 }
  },
})

// 全局守卫：登录/权限校验 + 标题
router.beforeEach((to) => {
  document.title = to.meta.title ? `${to.meta.title} - 简购比价` : '简购比价'
  const userStore = useUserStore()

  if (to.meta.requiresAuth && !userStore.isLoggedIn) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  if (to.meta.requiresAdmin) {
    if (!userStore.isLoggedIn) return { path: '/admin/login' }
    if (!userStore.isAdmin) return { path: '/admin/login' }
  }
})

export default router
