import { createRouter, createWebHistory } from 'vue-router'

// 页面组件导入
const HomeView = () => import('../views/HomeView.vue')
const QuestionListView = () => import('../views/QuestionListView.vue')
const QuestionDetailView = () => import('../views/QuestionDetailView.vue')
const SubjectListView = () => import('../views/SubjectListView.vue')
const AdminView = () => import('../views/AdminView.vue')
const LoginView = () => import('../views/LoginView.vue')
const UserProfileView = () => import('../views/UserProfileView.vue')
const UserSubjectView = () => import('../views/UserSubjectView.vue')
const UserQuestionView = () => import('../views/UserQuestionView.vue')
const HelpView = () => import('../views/HelpView.vue')

// 路由守卫
function requireAuth(to, from, next) {
  const user = localStorage.getItem('user')
  if (!user) {
    next('/login')
  } else {
    next()
  }
}

// 管理员路由守卫
function requireAdmin(to, from, next) {
  const userStr = localStorage.getItem('user')
  if (!userStr) {
    next('/login')
  } else {
    const user = JSON.parse(userStr)
    if (user.isAdmin === 1) {
      next()
    } else {
      next('/') // 非管理员重定向到首页
    }
  }
}

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: LoginView
  },
  {
    path: '/',
    name: 'Home',
    component: HomeView,
    beforeEnter: requireAuth
  },
  {
    path: '/questions',
    name: 'Questions',
    component: QuestionListView,
    beforeEnter: requireAuth
  },
  {
    path: '/question/:id',
    name: 'QuestionDetail',
    component: QuestionDetailView,
    props: true,
    beforeEnter: requireAuth
  },
  {
    path: '/subjects',
    name: 'Subjects',
    component: SubjectListView,
    beforeEnter: requireAuth
  },
  {
    path: '/admin',
    name: 'Admin',
    component: AdminView,
    beforeEnter: requireAdmin
  },
  {
    path: '/profile',
    name: 'Profile',
    component: UserProfileView,
    beforeEnter: requireAuth
  },
  {
    path: '/user/subjects',
    name: 'UserSubjects',
    component: UserSubjectView,
    beforeEnter: requireAuth
  },
  {
    path: '/user/questions',
    name: 'UserQuestions',
    component: UserQuestionView,
    beforeEnter: requireAuth
  },
  {
    path: '/help',
    name: 'Help',
    component: HelpView,
    beforeEnter: requireAuth
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 全局前置守卫
router.beforeEach((to, from, next) => {
  // 如果已经登录但访问登录页，则重定向到主页
  if (to.path === '/login') {
    const user = localStorage.getItem('user')
    if (user) {
      next('/')
      return
    }
  }
  next()
})

export default router