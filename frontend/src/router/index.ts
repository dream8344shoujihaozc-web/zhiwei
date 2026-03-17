import { createRouter, createWebHashHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = createRouter({
  history: createWebHashHistory(),
  routes: [
    { path: '/', redirect: '/buyer' },
    { path: '/login', name: 'Login', component: () => import('@/views/Login.vue'), meta: { guest: true } },
    { path: '/register', name: 'Register', component: () => import('@/views/Register.vue'), meta: { guest: true } },
    { path: '/screen', name: 'StatsScreen', component: () => import('@/views/admin/StatsScreen.vue'), meta: { role: 'admin', fullScreen: true } },
    {
      path: '/buyer',
      component: () => import('@/views/buyer/Layout.vue'),
      children: [
        { path: '', name: 'BuyerHome', component: () => import('@/views/buyer/Home.vue'), meta: { public: true } },
        { path: 'product/:id', name: 'ProductDetail', component: () => import('@/views/buyer/ProductDetail.vue'), meta: { public: true } },
        { path: 'cart', name: 'Cart', component: () => import('@/views/buyer/Cart.vue'), meta: { role: 'buyer' } },
        { path: 'checkout', name: 'Checkout', component: () => import('@/views/buyer/Checkout.vue'), meta: { role: 'buyer' } },
        { path: 'order', name: 'OrderList', component: () => import('@/views/buyer/OrderList.vue'), meta: { role: 'buyer' } },
        { path: 'order/:id', name: 'BuyerOrderDetail', component: () => import('@/views/buyer/OrderDetail.vue'), meta: { role: 'buyer' } },
        { path: 'diy', name: 'Diy', component: () => import('@/views/buyer/Diy.vue'), meta: { public: true } },
        { path: 'article', name: 'ArticleList', component: () => import('@/views/buyer/ArticleList.vue'), meta: { public: true } },
        { path: 'article/:id', name: 'ArticleDetail', component: () => import('@/views/buyer/ArticleDetail.vue'), meta: { public: true } },
        { path: 'tianti', name: 'Tianti', component: () => import('@/views/buyer/Tianti.vue'), meta: { public: true } },
        { path: 'chat', name: 'Chat', component: () => import('@/views/buyer/Chat.vue'), meta: { public: true } },
        { path: 'download', name: 'SystemDownload', component: () => import('@/views/buyer/SystemDownload.vue'), meta: { public: true } },
        { path: 'profile', name: 'BuyerProfile', component: () => import('@/views/shared/Profile.vue'), meta: { role: 'buyer' } },
      ]
    },
    {
      path: '/merchant',
      component: () => import('@/views/merchant/Layout.vue'),
      meta: { role: 'merchant' },
      children: [
        { path: '', name: 'MerchantHome', component: () => import('@/views/merchant/Home.vue') },
        { path: 'product', name: 'MerchantProduct', component: () => import('@/views/merchant/ProductList.vue') },
        { path: 'order', name: 'MerchantOrder', component: () => import('@/views/merchant/OrderList.vue') },
        { path: 'order/:id', name: 'MerchantOrderDetail', component: () => import('@/views/merchant/OrderDetail.vue') },
        { path: 'stats', name: 'MerchantStats', component: () => import('@/views/merchant/Stats.vue') },
        { path: 'profile', name: 'MerchantProfile', component: () => import('@/views/shared/Profile.vue') },
      ]
    },
    {
      path: '/admin',
      component: () => import('@/views/admin/Layout.vue'),
      meta: { role: 'admin' },
      children: [
        { path: '', name: 'AdminHome', component: () => import('@/views/admin/Home.vue') },
        { path: 'order', name: 'AdminOrder', component: () => import('@/views/admin/OrderList.vue') },
        { path: 'order/:id', name: 'AdminOrderDetail', component: () => import('@/views/admin/OrderDetail.vue') },
        { path: 'user', name: 'AdminUser', component: () => import('@/views/admin/UserList.vue') },
        { path: 'product', name: 'AdminProduct', component: () => import('@/views/admin/ProductAudit.vue') },
        { path: 'category', name: 'AdminCategory', component: () => import('@/views/admin/CategoryList.vue') },
        { path: 'brand', name: 'AdminBrand', component: () => import('@/views/admin/BrandList.vue') },
        { path: 'article', name: 'AdminArticle', component: () => import('@/views/admin/ArticleList.vue') },
        { path: 'stats', name: 'AdminStats', component: () => import('@/views/admin/Stats.vue') },
      ]
    },
  ]
})

router.beforeEach((to, _from, next) => {
  useUserStore().loadFromStorage()
  const user = useUserStore()
  if (to.meta.guest) {
    if (user.token) next({ path: user.role === 'admin' ? '/admin' : user.role === 'merchant' ? '/merchant' : '/buyer' })
    else next()
    return
  }
  const isPublic = to.matched.some((r) => r.meta.public === true)
  const needRole = to.meta.role as string | undefined

  if (!user.token) {
    if (isPublic) {
      next()
      return
    }
    next({ path: '/login', query: { redirect: to.fullPath } })
    return
  }
  if (needRole && user.role !== needRole) {
    next({ path: user.role === 'admin' ? '/admin' : user.role === 'merchant' ? '/merchant' : '/buyer' })
    return
  }
  if (to.path.startsWith('/merchant') && user.role !== 'merchant') {
    next({ path: user.role === 'admin' ? '/admin' : '/buyer' })
    return
  }
  if (to.path.startsWith('/admin') && user.role !== 'admin') {
    next({ path: user.role === 'merchant' ? '/merchant' : '/buyer' })
    return
  }
  next()
})

export default router
