<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useNoteStore } from '@/stores/noteStore'

const router = useRouter()
const noteStore = useNoteStore()
const query = ref('')
const results = ref([])
const loading = ref(false)
const searched = ref(false)

async function handleSearch() {
  if (!query.value.trim()) return
  loading.value = true
  searched.value = true
  try {
    results.value = await noteStore.semanticSearch(query.value, 10)
  } catch (e) {
    alert(e.message || '搜索失败')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <main class="min-h-screen bg-slate-950 p-8 text-slate-200">
    <div class="mx-auto max-w-3xl">
      <div class="mb-8 flex items-center justify-between">
        <h1 class="text-2xl font-bold text-emerald-400">语义搜索</h1>
        <router-link to="/notes" class="text-sm text-slate-400 hover:text-white">返回编辑器</router-link>
      </div>
      <div class="mb-8 flex gap-3">
        <input v-model="query" class="flex-1 rounded-xl border border-slate-700 bg-slate-900 px-4 py-3 text-white" placeholder="用自然语言描述你想找的内容…" @keyup.enter="handleSearch" />
        <button class="rounded-xl bg-emerald-600 px-6 py-3 text-white" :disabled="loading" @click="handleSearch">{{ loading ? '搜索中…' : '搜索' }}</button>
      </div>
      <div v-if="results.length" class="space-y-3">
        <article v-for="item in results" :key="item.id" class="cursor-pointer rounded-xl border border-slate-800 bg-slate-900/50 p-4 hover:border-emerald-600/30" @click="router.push({ name: 'note-editor', params: { id: item.id } })">
          <div class="flex justify-between"><h3 class="font-semibold">{{ item.title }}</h3><span class="text-xs text-emerald-400">{{ ((item.similarity || 0) * 100).toFixed(1) }}%</span></div>
          <p class="mt-2 line-clamp-2 text-sm text-slate-400">{{ item.contentplain }}</p>
        </article>
      </div>
      <p v-else-if="searched && !loading" class="py-20 text-center text-slate-600">未找到相关内容</p>
    </div>
  </main>
</template>
