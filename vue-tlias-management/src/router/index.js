import { createRouter, createWebHistory } from 'vue-router'
import { getToken } from '@/utils/storage'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/login',
      name: 'login',
      component: () => import('@/views/LoginView.vue'),
      meta: { public: true, title: '登录' },
    },
    {
      path: '/',
      component: () => import('@/layouts/AppLayout.vue'),
      redirect: '/home',
      children: [
        {
          path: 'home',
          name: 'home',
          component: () => import('@/views/HomeView.vue'),
          meta: { title: '首页' },
        },
        {
          path: 'class',
          name: 'class-overview',
          component: () => import('@/views/ClassOverviewView.vue'),
          meta: { title: '班级学员管理' },
        },
        {
          path: 'classes',
          name: 'classes',
          component: () => import('@/views/ClassManagementView.vue'),
          meta: { title: '班级管理' },
        },
        {
          path: 'students',
          name: 'students',
          component: () => import('@/views/StudentManagementView.vue'),
          meta: { title: '学员管理' },
        },
        {
          path: 'system',
          name: 'system-overview',
          component: () => import('@/views/SystemOverviewView.vue'),
          meta: { title: '系统信息管理' },
        },
        {
          path: 'departments',
          name: 'departments',
          component: () => import('@/views/DepartmentManagementView.vue'),
          meta: { title: '部门管理' },
        },
        {
          path: 'employees',
          name: 'employees',
          component: () => import('@/views/EmployeeManagementView.vue'),
          meta: { title: '员工管理' },
        },
        {
          path: 'statistics',
          name: 'statistics-overview',
          component: () => import('@/views/StatisticsOverviewView.vue'),
          meta: { title: '数据统计管理' },
        },
        {
          path: 'statistics/employees',
          name: 'employee-statistics',
          component: () => import('@/views/EmployeeStatisticsView.vue'),
          meta: { title: '员工信息统计' },
        },
        {
          path: 'statistics/students',
          name: 'student-statistics',
          component: () => import('@/views/StudentStatisticsView.vue'),
          meta: { title: '学员信息统计' },
        },
        {
          path: 'password',
          name: 'password',
          component: () => import('@/views/ChangePasswordView.vue'),
          meta: { title: '修改密码' },
        },
      ],
    },
    { path: '/:pathMatch(.*)*', redirect: '/home' },
  ],
})

router.beforeEach((to) => {
  const token = getToken()
  document.title = `${to.meta.title || 'tlias'} - tlias 智能学习辅助系统`

  if (to.meta.public) {
    return token && to.name === 'login' ? { name: 'home' } : true
  }

  if (!token) {
    return { name: 'login', query: { redirect: to.fullPath } }
  }

  return true
})

export default router
