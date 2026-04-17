import { createRouter, createWebHistory } from 'vue-router'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'
import { useUserStore } from '@/store/user'

NProgress.configure({ showSpinner: false })

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/login/register.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/',
    component: () => import('@/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页', icon: 'HomeFilled' }
      },
      // 系统管理
      {
        path: 'system/user',
        name: 'User',
        component: () => import('@/views/system/user/index.vue'),
        meta: { title: '用户管理', icon: 'User' }
      },
      {
        path: 'system/role',
        name: 'Role',
        component: () => import('@/views/system/role/index.vue'),
        meta: { title: '角色管理', icon: 'UserFilled' }
      },
      // 招聘管理
      {
        path: 'recruit/position',
        name: 'Position',
        component: () => import('@/views/recruit/position/index.vue'),
        meta: { title: '职位管理', icon: 'Document' }
      },
      {
        path: 'recruit/application',
        name: 'Application',
        component: () => import('@/views/recruit/application/index.vue'),
        meta: { title: '简历筛选', icon: 'List' }
      },
      {
        path: 'recruit/interview',
        name: 'Interview',
        component: () => import('@/views/recruit/interview/index.vue'),
        meta: { title: '面试管理', icon: 'Calendar' }
      },
      {
        path: 'recruit/company-audit',
        name: 'CompanyAudit',
        component: () => import('@/views/recruit/company-audit/index.vue'),
        meta: { title: '企业审核', icon: 'Stamp', roles: ['admin'] }
      },
      {
        path: 'recruit/my-company',
        name: 'MyCompany',
        component: () => import('@/views/recruit/my-company/index.vue'),
        meta: { title: '我的企业', icon: 'OfficeBuilding', roles: ['hr'] }
      },
      // 求职者端
      {
        path: 'seeker/profile',
        name: 'SeekerProfile',
        component: () => import('@/views/seeker/profile/index.vue'),
        meta: { title: '个人资料', icon: 'User' }
      },
      {
        path: 'seeker/resume',
        name: 'Resume',
        component: () => import('@/views/seeker/resume/index.vue'),
        meta: { title: '我的简历', icon: 'Document' }
      },
      {
        path: 'seeker/jobs',
        name: 'Jobs',
        component: () => import('@/views/seeker/jobs/index.vue'),
        meta: { title: '职位搜索', icon: 'Search' }
      },
      {
        path: 'seeker/applications',
        name: 'MyApplications',
        component: () => import('@/views/seeker/applications/index.vue'),
        meta: { title: '投递记录', icon: 'Tickets' }
      },
      // 统计分析
      {
        path: 'statistics/dashboard',
        name: 'StatsDashboard',
        component: () => import('@/views/statistics/dashboard/index.vue'),
        meta: { title: '数据看板', icon: 'DataAnalysis' }
      },
      // 个人中心
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/profile/index.vue'),
        meta: { title: '个人中心', icon: 'User' }
      },
      // 消息中心
      {
        path: 'message',
        name: 'Message',
        component: () => import('@/views/message/index.vue'),
        meta: { title: '消息中心', icon: 'Bell' }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/error/404.vue'),
    meta: { title: '404' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach(async (to, from, next) => {
  NProgress.start()
  document.title = to.meta.title ? `${to.meta.title} - 招聘管理系统` : '招聘管理系统'
  
  const userStore = useUserStore()
  const token = userStore.token
  
  if (to.path === '/login' || to.path === '/register') {
    next()
  } else if (!token) {
    next(`/login?redirect=${to.path}`)
  } else {
    next()
  }
})

router.afterEach(() => {
  NProgress.done()
})

export default router
