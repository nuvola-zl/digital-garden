<script setup>
import { watch } from 'vue'
import { useAiStore } from '@/stores/aiStore'
import { useRouter } from 'vue-router'

const props = defineProps({
  noteId: { type: String, default: null },
  content: { type: String, default: '' },
})

const aiStore = useAiStore()
const router = useRouter()

async function onSummary() {
  if (!props.content) return
  await aiStore.generateSummary(props.content)
}

async function onTags() {
  if (!props.content) return
  await aiStore.extractTags(props.content)
}

async function onRelated() {
  if (!props.noteId) return
  await aiStore.loadRelated(props.noteId)
}

watch(
  () => props.noteId,
  (id) => {
    if (id && props.content) {
      onTags()
      onRelated()
    } else {
      aiStore.reset()
    }
  }
)
</script>

<template>
  <aside class="flex h-full w-72 flex-col border-l border-slate-800 bg-slate-900/50">
    <header class="border-b border-slate-800 p-4">
      <h2 class="text-sm font-bold text-emerald-400">AI 助手</h2>
    </header>

    <div class="flex-1 space-y-4 overflow-y-auto p-4">
      <div class="rounded-lg border border-slate-700/50 bg-slate-800/50 p-3">
        <p class="mb-2 text-xs text-slate-400">智能标签</p>
        <div class="flex flex-wrap gap-2">
          <span
            v-for="tag in aiStore.tags"
            :key="tag"
            class="rounded-full border border-emerald-600/20 bg-emerald-600/10 px-2 py-0.5 text-xs text-emerald-400"
          >
            {{ tag }}
          </span>
          <span v-if="!aiStore.tags.length" class="text-xs text-slate-600">保存后自动生成</span>
        </div>
        <button type="button" class="mt-2 text-xs text-emerald-400 hover:underline" @click="onTags">
          刷新标签
        </button>
      </div>

      <div class="rounded-lg border border-slate-700/50 bg-slate-800/50 p-3">
        <p class="mb-2 text-xs text-slate-400">AI 摘要</p>
        <p class="text-sm leading-relaxed text-slate-300">{{ aiStore.summary || '点击生成摘要' }}</p>
        <button
          type="button"
          class="mt-2 w-full rounded bg-slate-700 py-1.5 text-xs text-slate-300 hover:bg-slate-600"
          :disabled="aiStore.loading"
          @click="onSummary"
        >
          {{ aiStore.loading ? '生成中…' : '生成摘要' }}
        </button>
      </div>

      <div class="rounded-lg border border-slate-700/50 bg-slate-800/50 p-3">
        <p class="mb-2 text-xs text-slate-400">相关笔记</p>
        <div v-if="aiStore.related.length" class="space-y-2">
          <button
            v-for="item in aiStore.related"
            :key="item.id"
            type="button"
            class="block w-full truncate text-left text-sm text-emerald-400 hover:underline"
            @click="router.push({ name: 'note-editor', params: { id: item.id } })"
          >
            {{ item.title }}
          </button>
        </div>
        <span v-else class="text-xs text-slate-600">暂无推荐</span>
        <button type="button" class="mt-2 text-xs text-emerald-400 hover:underline" @click="onRelated">
          刷新推荐
        </button>
      </div>
    </div>
  </aside>
</template>
