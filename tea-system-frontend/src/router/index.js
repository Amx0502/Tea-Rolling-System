import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../store'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { public: true }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue'),
    meta: { public: true }
  },
  {
    path: '/',
    name: 'Layout',
    component: () => import('../views/Layout.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('../views/Dashboard.vue') },
      { path: 'category', name: 'Category', component: () => import('../views/Category.vue') },
      { path: 'equipment', name: 'Equipment', component: () => import('../views/Equipment.vue') },
      { path: 'origin', name: 'Origin', component: () => import('../views/Origin.vue') },
      { path: 'process-param', name: 'ProcessParam', component: () => import('../views/ProcessParam.vue') },
      { path: 'query-recommend', name: 'QueryRecommend', component: () => import('../views/QueryRecommend.vue') },
      { path: 'optimize', name: 'Optimize', component: () => import('../views/Optimize.vue') },
      { path: 'process-record', name: 'ProcessRecord', component: () => import('../views/ProcessRecord.vue') }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  if (!to.meta.public && !userStore.token) {
    next('/login')
  } else {
    next()
  }
})

export default router
