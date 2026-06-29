import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue')
  },
  {
    path: '/test',
    name: 'TestInput',
    component: () => import('../views/TestInput.vue')
  },
  {
    path: '/home',
    name: 'Home',
    component: () => import('../views/Home.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('../views/Profile.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/matches',
    name: 'Matches',
    component: () => import('../views/Matches.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/mutual',
    name: 'Mutual',
    component: () => import('../views/Mutual.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/preferences',
    name: 'Preferences',
    component: () => import('../views/Preferences.vue'),
    meta: { requiresAuth: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const isLoggedIn = localStorage.getItem('user') !== null
  
  if (to.meta.requiresAuth && !isLoggedIn) {
    next('/')
  } else if (!to.meta.requiresAuth && isLoggedIn && to.path !== '/') {
    next('/home')
  } else {
    next()
  }
})

export default router