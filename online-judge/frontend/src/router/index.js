import { createRouter, createWebHistory } from 'vue-router'

// 路由配置
const routes = [
  { path: '/login', component: () => import('../views/login/index.vue'), meta: { title: '登录' } },
  { path: '/register', component: () => import('../views/login/register.vue'), meta: { title: '注册' } },
  {
    path: '/',
    component: () => import('../layout/index.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'dashboard', component: () => import('../views/dashboard/index.vue'), meta: { title: '首页统计' } },
      { path: 'problem', name: 'problem', component: () => import('../views/problem/index.vue'), meta: { title: '题目管理' } },
      { path: 'coding', name: 'coding', component: () => import('../views/coding/index.vue'), meta: { title: '在线编程' } },
      { path: 'coding/:id', name: 'codingDetail', component: () => import('../views/coding/detail.vue'), meta: { title: '答题' } },
      { path: 'submission', name: 'submission', component: () => import('../views/submission/index.vue'), meta: { title: '提交记录' } },
      { path: 'system/user', name: 'user', component: () => import('../views/system/user.vue'), meta: { title: '用户管理' } },
      { path: 'system/role', name: 'role', component: () => import('../views/system/role.vue'), meta: { title: '角色管理' } },
      { path: 'system/menu', name: 'menu', component: () => import('../views/system/menu.vue'), meta: { title: '菜单管理' } },
      { path: 'profile', name: 'profile', component: () => import('../views/profile/index.vue'), meta: { title: '个人信息' } }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 全局前置守卫：登录校验
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.path === '/login' || to.path === '/register') {
    next()
  } else if (!token) {
    next('/login')
  } else {
    next()
  }
})

export default router
