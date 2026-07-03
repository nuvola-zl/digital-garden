<script setup>
import { ref, onMounted } from 'vue'
import Navbar from './Navbar.vue'
import Sidebar from './Sidebar.vue'
import { STORAGE_KEYS } from '@/utils/constants'

const sidebarCollapsed = ref(false)

onMounted(() => {
  const saved = localStorage.getItem(STORAGE_KEYS.SIDEBAR_COLLAPSED)
  if (saved !== null) sidebarCollapsed.value = saved === 'true'
})

function toggleSidebar() {
  sidebarCollapsed.value = !sidebarCollapsed.value
  localStorage.setItem(STORAGE_KEYS.SIDEBAR_COLLAPSED, String(sidebarCollapsed.value))
}
</script>

<template>
  <div class="flex min-h-screen bg-slate-950">
    <Sidebar :collapsed="sidebarCollapsed" @toggle="toggleSidebar" />
    <div class="flex flex-1 flex-col overflow-hidden">
      <Navbar @toggle-sidebar="toggleSidebar" />
      <main class="flex-1 overflow-auto p-6">
        <slot />
      </main>
    </div>
  </div>
</template>
