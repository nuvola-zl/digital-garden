<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/authStore'

const emit = defineEmits(['toggle-sidebar'])

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const pageTitle = computed(() => {
  const titles = {
    settings: '设置',
    notes: '笔记',
    graph: '知识图谱',
    review: '每日回顾',
    search: '搜索',
  }
  return titles[route.name] || 'Digital Garden'
})

function logout() {
  authStore.logout()
  router.push({ name: 'login' })
}
</script>

<template>
  <header class="flex h-14 items-center justify-between border-b border-slate-800 bg-slate-900/80 px-4 backdrop-blur">
    <div class="flex items-center gap-3">
      <button
        type="button"
        class="rounded-lg p-2 text-slate-400 hover:bg-slate-800 hover:text-slate-200"
        aria-label="切换侧边栏"
        @click="emit('toggle-sidebar')"
      >
        <svg class="h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 6h16M4 12h16M4 18h16" />
        </svg>
      </button>
      <h1 class="text-lg font-semibold text-slate-100">{{ pageTitle }}</h1>
    </div>

    <div class="flex items-center gap-4">
      <router-link
        :to="{ name: 'search' }"
        class="text-sm text-slate-400 transition hover:text-emerald-400"
      >
        搜索
      </router-link>
      <span v-if="authStore.user" class="text-sm text-slate-400">
        {{ authStore.user.username || authStore.user.email }}
      </span>
      <button type="button" class="btn-secondary text-xs" @click="logout">
        退出
      </button>
    </div>
  </header>
</template>
