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
    redirect: '/equipment/list',
    children: [
      {
        path: 'equipment/list',
        name: 'EquipmentList',
        component: () => import('../views/equipment/EquipmentList.vue'),
        meta: { title: '设备查询', roles: ['STUDENT', 'ADMIN', 'SUPER_ADMIN'] }
      },
      {
        path: 'equipment/manage',
        name: 'EquipmentManage',
        component: () => import('../views/equipment/EquipmentManage.vue'),
        meta: { title: '设备维护', roles: ['ADMIN', 'SUPER_ADMIN'] }
      },
      {
        path: 'borrow/apply',
        name: 'BorrowApply',
        component: () => import('../views/borrow/BorrowApply.vue'),
        meta: { title: '借用申请', roles: ['STUDENT'] }
      },
      {
        path: 'borrow/my',
        name: 'BorrowMy',
        component: () => import('../views/borrow/BorrowMy.vue'),
        meta: { title: '我的申请', roles: ['STUDENT'] }
      },
      {
        path: 'borrow/audit',
        name: 'BorrowAudit',
        component: () => import('../views/borrow/BorrowAudit.vue'),
        meta: { title: '借用审批', roles: ['ADMIN', 'SUPER_ADMIN'] }
      },
      {
        path: 'borrow/records',
        name: 'BorrowRecords',
        component: () => import('../views/borrow/BorrowRecords.vue'),
        meta: { title: '借用记录', roles: ['STUDENT', 'ADMIN', 'SUPER_ADMIN'] }
      },
      {
        path: 'stats/usage',
        name: 'StatsUsage',
        component: () => import('../views/StatsUsage.vue'),
        meta: { title: '使用率统计', roles: ['ADMIN', 'SUPER_ADMIN'] }
      },
      {
        path: 'user/list',
        name: 'UserList',
        component: () => import('../views/UserList.vue'),
        meta: { title: '用户管理', roles: ['SUPER_ADMIN'] }
      },
      {
        path: 'notice/list',
        name: 'NoticeList',
        component: () => import('../views/NoticeList.vue'),
        meta: { title: '公告管理', roles: ['STUDENT', 'ADMIN', 'SUPER_ADMIN'] }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫：未登录跳转登录页，越权跳转首页
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const user = JSON.parse(localStorage.getItem('user') || 'null')
  if (to.path === '/login') {
    next()
    return
  }
  if (!token) {
    next('/login')
    return
  }
  const roles = to.meta.roles
  if (roles && user && !roles.includes(user.role)) {
    next('/equipment/list')
    return
  }
  next()
})

export default router
