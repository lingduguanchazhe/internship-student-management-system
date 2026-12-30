import { createRouter, createWebHistory } from 'vue-router'
import LoginView from '../views/LoginView.vue'
import StudentView from '../views/StudentView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', component: LoginView },
    { path: '/students', component: StudentView, meta: { requiresAuth: true } },
    { path: '/', redirect: '/students' }
  ]
})

router.beforeEach((to) => {
  const token = localStorage.getItem('sms_token')
  if (to.meta.requiresAuth && !token) {
    return '/login'
  }
  if (to.path === '/login' && token) {
    return '/students'
  }
  return true
})

export default router
