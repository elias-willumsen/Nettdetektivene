import { createRouter, createWebHistory } from 'vue-router'

import AppView from '@/App.vue'
import TestRoute from '@/view/test/TestRoute.vue'
import TestRouteLogin from '@/view/test/TestRouteLogin.vue'
import NotFoundPage from '@/view/test/TestNotFound.vue'

const routes = [
  {
    path: '/',
    component: AppView,
    meta: {
      requiresAuth: true,
    }
  },
  {
    path: '/:catchAll(.*)',
    name: 'NotFound',
    component: NotFoundPage,
  },
  {
    path: '/login',
    component: TestRouteLogin,
    meta: {
      requiresAuth: false,
    }
  },
  {
    path: '/test',
    component: TestRoute,
    meta: {
      requiresAuth: true,
    }
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

/** Auth */
router.beforeEach((to) => {
  const loginToken = !!localStorage.getItem('token')
  if(to.meta.requiresAuth && !loginToken) {
    return { path: '/login'}
  }

  return true
})

export default router
