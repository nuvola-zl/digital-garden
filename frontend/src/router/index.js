import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/authStore'

const routes = [
  {
    path: '/',
    redirect: '/notes',
  },
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/auth/LoginView.vue'),
    meta: { hideLayout: true, guestOnly: true },
  },
  {
    path: '/register',
    name: 'register',
    component: () => import('@/views/auth/RegisterView.vue'),
    meta: { hideLayout: true, guestOnly: true },
  },
  {
    path: '/notes',
    name: 'notes',
    component: () => import('@/views/editor/EditorView.vue'),
    meta: { hideLayout: true, requiresAuth: true },
  },
  {
    path: '/notes/:id',
    name: 'note-editor',
    component: () => import('@/views/editor/EditorView.vue'),
    meta: { hideLayout: true, requiresAuth: true },
  },
  {
    path: '/graph',
    name: 'graph',
    component: () => import('@/views/graph/GraphView.vue'),
    meta: { hideLayout: true, requiresAuth: true },
  },
  {
    path: '/review',
    name: 'review',
    component: () => import('@/views/review/DailyReviewView.vue'),
    meta: { hideLayout: true, requiresAuth: true },
  },
  {
    path: '/search',
    name: 'search',
    component: () => import('@/views/search/SearchView.vue'),
    meta: { hideLayout: true, requiresAuth: true },
  },
  {
    path: '/settings',
    name: 'settings',
    component: () => import('@/views/settings/SettingsView.vue'),
    meta: { requiresAuth: true },
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach(async (to, _from, next) => {
  const authStore = useAuthStore()

  if (authStore.token && !authStore.user) {
    await authStore.fetchProfile()
  }

  if (to.meta.requiresAuth && !authStore.isAuthenticated) {
    next({ name: 'login', query: { redirect: to.fullPath } })
    return
  }

  if (to.meta.guestOnly && authStore.isAuthenticated) {
    next({ name: 'notes' })
    return
  }

  next()
})

export default router
