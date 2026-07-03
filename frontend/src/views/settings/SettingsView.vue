<script setup>
import { ref, onMounted } from 'vue'
import { useAuthStore } from '@/stores/authStore'
import * as authApi from '@/api/auth'

const authStore = useAuthStore()

const profile = ref({
  username: '',
  email: '',
})
const passwordForm = ref({
  currentPassword: '',
  newPassword: '',
  confirmPassword: '',
})
const message = ref('')
const error = ref('')

onMounted(async () => {
  await authStore.fetchProfile()
  if (authStore.user) {
    profile.value = {
      username: authStore.user.username || '',
      email: authStore.user.email || '',
    }
  }
})

async function saveProfile() {
  message.value = ''
  error.value = ''
  try {
    await authApi.updateProfile(profile.value)
    await authStore.fetchProfile()
    message.value = '资料已更新'
  } catch (e) {
    error.value = e.response?.data?.message || e.message || '更新失败'
  }
}

async function changePassword() {
  message.value = ''
  error.value = ''

  if (passwordForm.value.newPassword !== passwordForm.value.confirmPassword) {
    error.value = '两次新密码不一致'
    return
  }

  try {
    await authApi.changePassword({
      currentPassword: passwordForm.value.currentPassword,
      newPassword: passwordForm.value.newPassword,
    })
    passwordForm.value = { currentPassword: '', newPassword: '', confirmPassword: '' }
    message.value = '密码已更新'
  } catch (e) {
    error.value = e.response?.data?.message || e.message || '密码更新失败'
  }
}
</script>

<template>
  <section class="mx-auto max-w-xl space-y-8">
    <header>
      <h2 class="text-xl font-semibold text-slate-100">账户设置</h2>
      <p class="text-sm text-slate-400">管理个人资料与安全选项</p>
    </header>

    <p v-if="message" class="text-sm text-emerald-400">{{ message }}</p>
    <p v-if="error" class="text-sm text-red-400">{{ error }}</p>

    <form class="card space-y-4 p-6" @submit.prevent="saveProfile">
      <h3 class="font-medium text-slate-200">个人资料</h3>
      <label class="block">
        <span class="mb-1 block text-sm text-slate-400">用户名</span>
        <input v-model="profile.username" type="text" class="input-field" />
      </label>
      <label class="block">
        <span class="mb-1 block text-sm text-slate-400">邮箱</span>
        <input v-model="profile.email" type="email" class="input-field" />
      </label>
      <button type="submit" class="btn-primary">保存资料</button>
    </form>

    <form class="card space-y-4 p-6" @submit.prevent="changePassword">
      <h3 class="font-medium text-slate-200">修改密码</h3>
      <label class="block">
        <span class="mb-1 block text-sm text-slate-400">当前密码</span>
        <input v-model="passwordForm.currentPassword" type="password" class="input-field" />
      </label>
      <label class="block">
        <span class="mb-1 block text-sm text-slate-400">新密码</span>
        <input v-model="passwordForm.newPassword" type="password" class="input-field" />
      </label>
      <label class="block">
        <span class="mb-1 block text-sm text-slate-400">确认新密码</span>
        <input v-model="passwordForm.confirmPassword" type="password" class="input-field" />
      </label>
      <button type="submit" class="btn-primary">更新密码</button>
    </form>
  </section>
</template>
