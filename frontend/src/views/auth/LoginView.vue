<script setup>
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/authStore'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const form = ref({ username: '', password: '' })
const error = ref('')

async function handleSubmit() {
  error.value = ''
  try {
    await authStore.login(form.value)
    router.push(route.query.redirect?.toString() || '/notes')
  } catch (e) {
    error.value = e.message || '登录失败'
  }
}
</script>

<template>
  <main class="flex min-h-screen items-center justify-center bg-slate-950 px-4">
    <section class="w-full max-w-md rounded-2xl border border-slate-800 bg-slate-900/80 p-8">
      <h1 class="mb-2 text-2xl font-bold text-emerald-400">知识花园</h1>
      <p class="mb-6 text-sm text-slate-400">AI 驱动的个人知识管理</p>

      <form class="space-y-4" @submit.prevent="handleSubmit">
        <label class="block">
          <span class="mb-1 block text-sm text-slate-400">用户名</span>
          <input v-model="form.username" type="text" required class="w-full rounded-lg border border-slate-700 bg-slate-800 px-3 py-2 text-white" />
        </label>
        <label class="block">
          <span class="mb-1 block text-sm text-slate-400">密码</span>
          <input v-model="form.password" type="password" required class="w-full rounded-lg border border-slate-700 bg-slate-800 px-3 py-2 text-white" />
        </label>
        <p v-if="error" class="text-sm text-red-400">{{ error }}</p>
        <button type="submit" class="w-full rounded-lg bg-emerald-600 py-2.5 font-medium text-white hover:bg-emerald-500" :disabled="authStore.loading">
          {{ authStore.loading ? '登录中…' : '登录' }}
        </button>
      </form>

      <p class="mt-6 text-center text-sm text-slate-500">
        还没有账号？
        <router-link :to="{ name: 'register' }" class="text-emerald-400 hover:underline">注册</router-link>
      </p>
    </section>
  </main>
</template>
