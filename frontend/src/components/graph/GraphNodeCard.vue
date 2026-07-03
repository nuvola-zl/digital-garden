<script setup>
import { formatDateTime } from '@/utils/dateFormat'

const props = defineProps({
  node: { type: Object, default: null },
})

const emit = defineEmits(['open', 'close'])

function openNote() {
  emit('open', props.node)
}
</script>

<template>
  <section v-if="node" class="card w-72 p-4">
    <header class="mb-3 flex items-start justify-between">
      <h3 class="font-semibold text-slate-100">{{ node.label || node.title || '未命名' }}</h3>
      <button
        type="button"
        class="text-slate-500 hover:text-slate-300"
        aria-label="关闭"
        @click="emit('close')"
      >
        ×
      </button>
    </header>

    <p v-if="node.type" class="mb-2 text-xs uppercase text-emerald-500">{{ node.type }}</p>
    <p v-if="node.summary" class="mb-3 line-clamp-3 text-sm text-slate-400">{{ node.summary }}</p>

    <ul v-if="node.tags?.length" class="mb-3 flex flex-wrap gap-1">
      <li
        v-for="tag in node.tags"
        :key="tag"
        class="rounded bg-slate-800 px-2 py-0.5 text-xs text-emerald-400"
      >
        #{{ tag }}
      </li>
    </ul>

    <p v-if="node.updatedAt" class="mb-3 text-xs text-slate-500">
      更新于 {{ formatDateTime(node.updatedAt) }}
    </p>

    <button type="button" class="btn-primary w-full text-sm" @click="openNote">
      打开笔记
    </button>
  </section>
</template>
