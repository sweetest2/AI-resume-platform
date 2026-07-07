import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/',
    component: () => import('../views/Layout.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('../views/Dashboard.vue') },
      { path: 'resume', name: 'Resume', component: () => import('../views/Resume.vue') },
      { path: 'jd', name: 'Jd', component: () => import('../views/Jd.vue') },
      { path: 'agent', name: 'Agent', component: () => import('../views/Agent.vue') },
      { path: 'interview', name: 'Interview', component: () => import('../views/Interview.vue') },
      { path: 'report', name: 'Report', component: () => import('../views/Report.vue') }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.path !== '/login' && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
