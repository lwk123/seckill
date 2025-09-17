import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = createRouter({
  history: createWebHistory(),
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) {
      return savedPosition
    } else {
      return { top: 0 }
    }
  },
  routes: [
    {
      path: '/',
      name: 'home',
      component: () => import(/* webpackPrefetch: true */ '@/views/HomeView.vue'),
      meta: { 
        requiresAuth: true,
        preload: true 
      }
    },
    {
      path: '/login',
      name: 'login',
      component: () => import(/* webpackChunkName: "auth" */ '@/views/LoginView.vue')
    },
    {
      path: '/register',
      name: 'register',
      component: () => import(/* webpackChunkName: "auth" */ '@/views/RegisterView.vue')
    },
    {
      path: '/products',
      name: 'products',
      component: () => import(/* webpackPrefetch: true */ '@/views/ProductListView.vue'),
      meta: { 
        requiresAuth: true,
        preload: true 
      }
    },
    {
      path: '/products/:id',
      name: 'product-detail',
      component: () => import(/* webpackChunkName: "product" */ '@/views/ProductDetailView.vue'),
      meta: { 
        requiresAuth: true,
        preload: true 
      }
    },
    {
      path: '/orders',
      name: 'orders',
      component: () => import(/* webpackChunkName: "order" */ '@/views/OrderListView.vue'),
      meta: { 
        requiresAuth: true,
        preload: true 
      }
    },
    {
      path: '/:pathMatch(.*)*',
      redirect: '/'
    }
  ]
})

// 预加载关键路由
const preloadRoutes = router.getRoutes().filter(route => route.meta?.preload)
preloadRoutes.forEach(route => {
  if (typeof route.component === 'function') {
    route.component()
  }
})

router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()
  
  if (to.meta.requiresAuth && !authStore.isAuthenticated) {
    next('/login')
  } else {
    next()
  }
})

export default router