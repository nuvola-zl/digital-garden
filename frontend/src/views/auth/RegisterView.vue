<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/authStore'

const router = useRouter()
const authStore = useAuthStore()

const form = ref({ username: '', email: '', password: '', confirmPassword: '' })
const error = ref('')

async function handleSubmit() {
  if (form.value.password !== form.value.confirmPassword) {
    error.value = '两次密码不一致'
    return
  }
  error.value = ''
  try {
    await authStore.register({
      username: form.value.username,
      email: form.value.email,
      password: form.value.password,
    })
    alert('注册成功，请登录')
    router.push('/login')
  } catch (e) {
    error.value = e.message || '注册失败'
  }
}
</script>

<template>
  <main class="flex min-h-screen items-center justify-center bg-slate-950 px-4">
    <section class="w-full max-w-md rounded-2xl border border-slate-800 bg-slate-900/80 p-8">
      <h1 class="mb-6 text-2xl font-bold text-emerald-400">创建账号</h1>
      <form class="space-y-4" @submit.prevent="handleSubmit">
        <input v-model="form.username" placeholder="用户名" required minlength="3" class="w-full rounded-lg border border-slate-700 bg-slate-800 px-3 py-2 text-white" />
        <input v-model="form.email" type="email" placeholder="邮箱" required class="w-full rounded-lg border border-slate-700 bg-slate-800 px-3 py-2 text-white" />
        <input v-model="form.password" type="password" placeholder="密码" required minlength="6" class="w-full rounded-lg border border-slate-700 bg-slate-800 px-3 py-2 text-white" />
        <input v-model="form.confirmPassword" type="password" placeholder="确认密码" required class="w-full rounded-lg border border-slate-700 bg-slate-800 px-3 py-2 text-white" />
        <p v-if="error" class="text-sm text-red-400">{{ error }}</p>
        <button type="submit" class="w-full rounded-lg bg-emerald-600 py-2.5 text-white hover:bg-emerald-500">注册</button>
      </form>
      <p class="mt-6 text-center text-sm text-slate-500">
        <router-link to="/login" class="text-emerald-400 hover:underline">去登录</router-link>
      </p>
    </section>
  </main>
</template>
