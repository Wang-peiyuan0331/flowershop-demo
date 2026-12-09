/**
 * 三套角色路由树：登录后按 role 动态挂载（router.addRoute），
 * 未登录或角色不匹配时这些路由根本不存在，做到“路由层隔离”。
 * 接口层隔离由后端 Security + JWT role 保证，前端这层只是体验优化。
 */

export const customerRoutes = {
  path: '/',
  component: () => import('@/layouts/CustomerLayout.vue'),
  meta: { role: 'CUSTOMER' },
  children: [
    {
      path: '',
      name: 'CustomerHome',
      component: () => import('@/views/customer/Home.vue'),
      meta: { title: '首页', role: 'CUSTOMER' }
    },
    {
      path: 'products',
      name: 'CustomerProducts',
      component: () => import('@/views/customer/Products.vue'),
      meta: { title: '全部鲜花', role: 'CUSTOMER' }
    },
    {
      path: 'product/:id',
      name: 'CustomerProductDetail',
      component: () => import('@/views/customer/ProductDetail.vue'),
      meta: { title: '商品详情', role: 'CUSTOMER' }
    },
    {
      path: 'shop/:merchantId',
      name: 'CustomerShop',
      component: () => import('@/views/customer/Shop.vue'),
      meta: { title: '店铺主页', role: 'CUSTOMER' }
    },
    {
      path: 'notices',
      name: 'CustomerNotices',
      component: () => import('@/views/customer/Notices.vue'),
      meta: { title: '公告资讯', role: 'CUSTOMER' }
    },
    {
      path: 'favorites',
      name: 'CustomerFavorites',
      component: () => import('@/views/customer/Favorites.vue'),
      meta: { title: '我的收藏', role: 'CUSTOMER' }
    },
    {
      path: 'cart',
      name: 'CustomerCart',
      component: () => import('@/views/customer/Cart.vue'),
      meta: { title: '购物车', role: 'CUSTOMER' }
    },
    {
      path: 'checkout',
      name: 'CustomerCheckout',
      component: () => import('@/views/customer/Checkout.vue'),
      meta: { title: '确认订单', role: 'CUSTOMER' }
    },
    {
      path: 'orders',
      name: 'CustomerOrders',
      component: () => import('@/views/customer/Orders.vue'),
      meta: { title: '我的订单', role: 'CUSTOMER' }
    },
    {
      path: 'profile',
      name: 'CustomerProfile',
      component: () => import('@/views/customer/Profile.vue'),
      meta: { title: '个人中心', role: 'CUSTOMER' }
    }
  ]
}

export const merchantRoutes = {
  path: '/merchant',
  component: () => import('@/layouts/MerchantLayout.vue'),
  meta: { role: 'MERCHANT' },
  children: [
    {
      path: '',
      redirect: '/merchant/dashboard'
    },
    {
      path: 'dashboard',
      name: 'MerchantDashboard',
      component: () => import('@/views/merchant/Dashboard.vue'),
      meta: { title: '商家看板', role: 'MERCHANT' }
    },
    {
      path: 'products',
      name: 'MerchantProducts',
      component: () => import('@/views/merchant/Products.vue'),
      meta: { title: '商品管理', role: 'MERCHANT' }
    },
    {
      path: 'orders',
      name: 'MerchantOrders',
      component: () => import('@/views/merchant/Orders.vue'),
      meta: { title: '订单管理', role: 'MERCHANT' }
    },
    {
      path: 'reviews',
      name: 'MerchantReviews',
      component: () => import('@/views/merchant/Reviews.vue'),
      meta: { title: '评价管理', role: 'MERCHANT' }
    },
    {
      path: 'after-sales',
      name: 'MerchantAfterSales',
      component: () => import('@/views/merchant/AfterSales.vue'),
      meta: { title: '售后处理', role: 'MERCHANT' }
    },
    {
      path: 'shop',
      name: 'MerchantShopProfile',
      component: () => import('@/views/merchant/ShopProfile.vue'),
      meta: { title: '店铺设置', role: 'MERCHANT' }
    }
  ]
}

export const adminRoutes = {
  path: '/admin',
  component: () => import('@/layouts/AdminLayout.vue'),
  meta: { role: 'ADMIN' },
  children: [
    {
      path: '',
      redirect: '/admin/dashboard'
    },
    {
      path: 'dashboard',
      name: 'AdminDashboard',
      component: () => import('@/views/admin/Dashboard.vue'),
      meta: { title: '平台看板', role: 'ADMIN' }
    },
    {
      path: 'categories',
      name: 'AdminCategories',
      component: () => import('@/views/admin/Categories.vue'),
      meta: { title: '分类管理', role: 'ADMIN' }
    },
    {
      path: 'products',
      name: 'AdminProducts',
      component: () => import('@/views/admin/Products.vue'),
      meta: { title: '商品管理', role: 'ADMIN' }
    },
    {
      path: 'orders',
      name: 'AdminOrders',
      component: () => import('@/views/admin/Orders.vue'),
      meta: { title: '订单管理', role: 'ADMIN' }
    },
    {
      path: 'users',
      name: 'AdminUsers',
      component: () => import('@/views/admin/Users.vue'),
      meta: { title: '用户管理', role: 'ADMIN' }
    },
    {
      path: 'merchants',
      name: 'AdminMerchants',
      component: () => import('@/views/admin/Merchants.vue'),
      meta: { title: '商家管理', role: 'ADMIN' }
    },
    {
      path: 'operation-logs',
      name: 'AdminOperationLogs',
      component: () => import('@/views/admin/OperationLogs.vue'),
      meta: { title: '操作日志', role: 'ADMIN' }
    },
    {
      path: 'banners',
      name: 'AdminBanners',
      component: () => import('@/views/admin/Banners.vue'),
      meta: { title: '轮播图管理', role: 'ADMIN' }
    },
    {
      path: 'notices',
      name: 'AdminNotices',
      component: () => import('@/views/admin/Notices.vue'),
      meta: { title: '公告管理', role: 'ADMIN' }
    },
    {
      path: 'profile',
      name: 'AdminProfile',
      component: () => import('@/views/admin/Profile.vue'),
      meta: { title: '个人资料', role: 'ADMIN' }
    }
  ]
}

export const roleRoutes = {
  CUSTOMER: customerRoutes,
  MERCHANT: merchantRoutes,
  ADMIN: adminRoutes
}
