<script setup>
import { ref, computed } from 'vue'
import { useGraphStore } from '@/stores/graphStore'

const emit = defineEmits(['path-found'])

const graphStore = useGraphStore()
const fromId = ref('')
const toId = ref('')
const searching = ref(false)
const error = ref('')

const nodes = computed(() => graphStore.nodes)

async function findPath() {
  error.value = ''
  if (!fromId.value || !toId.value) {
    error.value = '请选择起点和终点'
    return
  }
  searching.value = true
  try {
    const result = await graphStore.findPath(fromId.value, toId.value)
    if (!result?.found) {
      error.value = '未找到路径'
      emit('path-found', [])
    } else {
      emit('path-found', [fromId.value, toId.value])
    }
  } catch (e) {
    error.value = e.message || '路径查询失败'
  } finally {
    searching.value = false
  }
}
</script>

<template>
  <div class="rounded-lg border border-slate-700 bg-slate-800/50 p-3">
    <p class="mb-2 text-xs font-medium text-slate-400">路径发现</p>
    <div class="mb-2 flex gap-2">
      <select v-model="fromId" class="flex-1 rounded border border-slate-700 bg-slate-900 px-2 py-1 text-xs text-white">
        <option value="">起点</option>
        <option v-for="n in nodes" :key="n.id" :value="n.id">{{ n.title }}</option>
      </select>
      <span class="self-center text-slate-500">→</span>
      <select v-model="toId" class="flex-1 rounded border border-slate-700 bg-slate-900 px-2 py-1 text-xs text-white">
        <option value="">终点</option>
        <option v-for="n in nodes" :key="'t-' + n.id" :value="n.id">{{ n.title }}</option>
      </select>
    </div>
    <button
      type="button"
      class="w-full rounded border border-emerald-600/30 bg-emerald-600/20 py-1.5 text-xs text-emerald-400"
      :disabled="searching"
      @click="findPath"
    >
      {{ searching ? '计算中…' : '查找最短路径' }}
    </button>
    <p v-if="graphStore.pathResult?.found" class="mt-2 text-xs text-emerald-400">
      路径长度：{{ graphStore.pathResult.hops }} 跳
    </p>
    <p v-if="error" class="mt-2 text-xs text-red-400">{{ error }}</p>
  </div>
</template>
