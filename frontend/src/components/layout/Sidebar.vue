<script setup>
import { useRoute } from 'vue-router'

defineProps({
  collapsed: { type: Boolean, default: false },
})

defineEmits(['toggle'])

const route = useRoute()

const navItems = [
  { name: 'notes', label: '笔记', icon: 'M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z' },
  { name: 'graph', label: '图谱', icon: 'M13.828 10.172a4 4 0 00-5.656 0l-4 4a4 4 0 105.656 5.656l1.102-1.101m-.758-4.899a4 4 0 005.656 0l4-4a4 4 0 00-5.656-5.656l-1.1 1.1' },
  { name: 'review', label: '回顾', icon: 'M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z' },
  { name: 'search', label: '搜索', icon: 'M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z' },
  { name: 'settings', label: '设置', icon: 'M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.065 2.572c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.572 1.065c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.065-2.572c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z' },
]

function isActive(name) {
  return route.name === name || route.name?.startsWith?.(name)
}
</script>

<template>
  <aside
    :class="[
      'flex flex-col border-r border-slate-800 bg-slate-900 transition-all duration-200',
      collapsed ? 'w-16' : 'w-56',
    ]"
  >
    <div class="flex h-14 items-center border-b border-slate-800 px-4">
      <router-link to="/" class="flex items-center gap-2 font-semibold text-emerald-400">
        <span class="text-xl">🌿</span>
        <span v-if="!collapsed" class="truncate">Garden</span>
      </router-link>
    </div>

    <nav class="flex-1 space-y-1 p-2">
      <router-link
        v-for="item in navItems"
        :key="item.name"
        :to="{ name: item.name }"
        :class="[
          'flex items-center gap-3 rounded-lg px-3 py-2.5 text-sm transition',
          isActive(item.name)
            ? 'bg-emerald-600/20 text-emerald-400'
            : 'text-slate-400 hover:bg-slate-800 hover:text-slate-200',
        ]"
        :title="item.label"
      >
        <svg class="h-5 w-5 shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" :d="item.icon" />
        </svg>
        <span v-if="!collapsed">{{ item.label }}</span>
      </router-link>
    </nav>
  </aside>
</template>
