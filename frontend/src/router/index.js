import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录 - 建筑工程材料进场验收登记与检测报告关联系统' }
  },
  {
    path: '/',
    component: () => import('@/layouts/DefaultLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '控制台概览' }
      },

      // F1 基础数据
      {
        path: 'basicdata/material',
        name: 'BasicDataMaterial',
        component: () => import('@/views/F1-basicdata/material/index.vue'),
        meta: { title: '基础数据 - 材料字典' }
      },
      {
        path: 'basicdata/project',
        name: 'BasicDataProject',
        component: () => import('@/views/F1-basicdata/project/index.vue'),
        meta: { title: '基础数据 - 工程项目' }
      },
      {
        path: 'basicdata/supplier',
        name: 'BasicDataSupplier',
        component: () => import('@/views/F1-basicdata/supplier/index.vue'),
        meta: { title: '基础数据 - 供应商档案' }
      },
      {
        path: 'basicdata/lab',
        name: 'BasicDataLab',
        component: () => import('@/views/F1-basicdata/lab/index.vue'),
        meta: { title: '基础数据 - 检测机构' }
      },

      // F2 ~ F9
      {
        path: 'acceptance',
        name: 'Acceptance',
        component: () => import('@/views/F2-acceptance/index.vue'),
        meta: { title: '进场验收管理' }
      },
      {
        path: 'sampling',
        name: 'Sampling',
        component: () => import('@/views/F3-sampling/index.vue'),
        meta: { title: '取样送检管理' }
      },
      {
        path: 'reports',
        name: 'Reports',
        component: () => import('@/views/F4-report/index.vue'),
        meta: { title: '检测报告管理' }
      },
      {
        path: 'report-links',
        name: 'ReportLinks',
        component: () => import('@/views/F5-link/index.vue'),
        meta: { title: '多维报告关联' }
      },
      {
        path: 'recheck',
        name: 'Recheck',
        component: () => import('@/views/F6-recheck/index.vue'),
        meta: { title: '加倍复检管理' }
      },
      {
        path: 'trace',
        name: 'Trace',
        component: () => import('@/views/F7-trace/index.vue'),
        meta: { title: '质量一码追溯' }
      },
      {
        path: 'statistics',
        name: 'Statistics',
        component: () => import('@/views/F8-statistics/index.vue'),
        meta: { title: '质量数据驾驶舱' }
      },
      {
        path: 'system/user',
        name: 'SystemUser',
        component: () => import('@/views/F9-system/user/index.vue'),
        meta: { title: '系统管理 - 用户管理' }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/F9-system/profile/index.vue'),
        meta: { title: '个人中心' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由全局守卫：未登录跳转 /login
router.beforeEach((to, from, next) => {
  document.title = to.meta.title || '建筑工程材料进场验收登记与检测报告关联系统'
  const token = localStorage.getItem('cmis_token')
  if (to.path !== '/login' && !token) {
    next('/login')
  } else if (to.path === '/login' && token) {
    next('/dashboard')
  } else {
    next()
  }
})

export default router
