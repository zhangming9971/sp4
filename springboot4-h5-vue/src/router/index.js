/**
 * 路由配置
 * 支持路由懒加载和路由守卫
 */

import { createRouter, createWebHashHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { ROUTER_CONFIG } from '@/config'

const routes = [
  {
    path: '/',
    redirect: ROUTER_CONFIG.defaultPath
  },
  {
    path: '/auth/login',
    name: 'Login',
    component: () => import('@/views/auth/Login.vue'),
    meta: {
      title: '登录',
      requiresAuth: false
    }
  },
  {
    path: '/auth/register',
    name: 'Register',
    component: () => import('@/views/auth/Register.vue'),
    meta: {
      title: '注册',
      requiresAuth: false
    }
  },
  {
    path: '/auth/forgot-password',
    name: 'ForgotPassword',
    component: () => import('@/views/auth/ForgotPassword.vue'),
    meta: {
      title: '忘记密码',
      requiresAuth: false
    }
  },
  {
    path: '/auth/reset-password',
    name: 'ResetPassword',
    component: () => import('@/views/auth/ResetPassword.vue'),
    meta: {
      title: '重置密码',
      requiresAuth: false
    }
  },
  {
    path: '/home',
    name: 'Home',
    component: () => import('@/views/home/Index.vue'),
    meta: {
      title: '首页',
      requiresAuth: false
    }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('@/views/profile/Index.vue'),
    meta: {
      title: '个人中心',
      requiresAuth: true
    }
  },
  {
    path: '/profile/edit',
    name: 'ProfileEdit',
    component: () => import('@/views/profile/Edit.vue'),
    meta: {
      title: '编辑个人信息',
      requiresAuth: true
    }
  },
  {
    path: '/profile/settings',
    name: 'ProfileSettings',
    component: () => import('@/views/profile/Settings.vue'),
    meta: {
      title: '系统设置',
      requiresAuth: true
    }
  },
  {
    path: '/profile/orders',
    name: 'ProfileOrders',
    component: () => import('@/views/profile/Orders.vue'),
    meta: {
      title: '我的订单',
      requiresAuth: true
    }
  },
  {
    path: '/profile/favorites',
    name: 'ProfileFavorites',
    component: () => import('@/views/profile/Favorites.vue'),
    meta: {
      title: '我的收藏',
      requiresAuth: true
    }
  },
  {
    path: '/profile/addresses',
    name: 'ProfileAddresses',
    component: () => import('@/views/profile/Addresses.vue'),
    meta: {
      title: '地址管理',
      requiresAuth: true
    }
  },
  {
    path: '/profile/coupons',
    name: 'ProfileCoupons',
    component: () => import('@/views/profile/Coupons.vue'),
    meta: {
      title: '优惠券',
      requiresAuth: true
    }
  },
  {
    path: '/search',
    name: 'Search',
    component: () => import('@/views/search/Index.vue'),
    meta: {
      title: '搜索',
      requiresAuth: false
    }
  },
  {
    path: '/message',
    name: 'Message',
    component: () => import('@/views/message/Index.vue'),
    meta: {
      title: '消息',
      requiresAuth: true
    }
  },
  {
    path: '/feedback',
    name: 'Feedback',
    component: () => import('@/views/feedback/Index.vue'),
    meta: {
      title: '意见反馈',
      requiresAuth: true
    }
  },
  {
    path: '/news',
    name: 'News',
    component: () => import('@/views/news/Index.vue'),
    meta: {
      title: '新闻',
      requiresAuth: false
    }
  },
  {
    path: '/market',
    name: 'Market',
    component: () => import('@/views/market/Index.vue'),
    meta: {
      title: '市场',
      requiresAuth: false
    }
  },
  {
    path: '/market/detail/:symbol',
    name: 'MarketDetail',
    component: () => import('@/views/market/Detail.vue'),
    meta: {
      title: '币种详情',
      requiresAuth: false
    }
  },
  {
    path: '/market/favorites',
    name: 'MarketFavorites',
    component: () => import('@/views/market/Favorites.vue'),
    meta: {
      title: '自选',
      requiresAuth: true
    }
  },
  {
    path: '/news/:id',
    name: 'NewsDetail',
    component: () => import('@/views/news/Detail.vue'),
    meta: {
      title: '新闻详情',
      requiresAuth: false
    }
  },
  {
    path: '/404',
    name: 'NotFound',
    component: () => import('@/views/error/404.vue'),
    meta: {
      title: '页面不存在',
      requiresAuth: false
    }
  },
  {
    path: '/:pathMatch(.*)*',
    // 404错误不跳转，静默处理（保持当前页面）
    beforeEnter: (to, from, next) => {
      // 静默处理，不跳转
      next(false)
    }
  }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  // 设置页面标题
  if (to.meta.title) {
    document.title = `${to.meta.title} - H5应用`
  }

  // 检查是否需要登录
  if (to.meta.requiresAuth) {
    const authStore = useAuthStore()
    if (!authStore.isLoggedIn) {
      // 未登录，跳转到登录页
      next({
        path: ROUTER_CONFIG.loginPath,
        query: { redirect: to.fullPath }
      })
      return
    }
  }

  next()
})

export default router

