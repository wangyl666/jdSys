import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/login/index.vue'),
      meta: { title: '登录', requiresAuth: false }
    },
    {
      path: '/',
      name: 'Layout',
      component: () => import('@/views/layout/index.vue'),
      redirect: '/dashboard',
      children: [
        {
          path: 'dashboard',
          name: 'Dashboard',
          component: () => import('@/views/dashboard/index.vue'),
          meta: { title: '首页', requiresAuth: true }
        },
        {
          path: 'room-types',
          name: 'RoomTypes',
          component: () => import('@/views/room-types/index.vue'),
          meta: { title: '房型管理', requiresAuth: true }
        },
        {
          path: 'rooms',
          name: 'Rooms',
          component: () => import('@/views/rooms/index.vue'),
          meta: { title: '房间管理', requiresAuth: true }
        },
        {
          path: 'check-in',
          name: 'CheckIn',
          component: () => import('@/views/check-in/index.vue'),
          meta: { title: '订单管理', requiresAuth: true }
        }
      ]
    }
  ]
})

router.beforeEach((to, _from, next) => {
  document.title = `${to.meta.title || '酒店管理系统'}`
  
  const token = localStorage.getItem('token')
  
  console.log('[路由守卫] 目标路由:', to.name, 'requiresAuth:', to.meta.requiresAuth)
  console.log('[路由守卫] 当前token:', token ? '存在' : '不存在')
  
  if (to.meta.requiresAuth && !token) {
    console.log('[路由守卫] 需要登录，跳转到登录页')
    next({ name: 'Login', query: { redirect: to.fullPath } })
  } else if (to.name === 'Login' && token) {
    console.log('[路由守卫] 已登录，跳转到首页')
    next({ name: 'Dashboard' })
  } else {
    console.log('[路由守卫] 正常放行')
    next()
  }
})

export default router
