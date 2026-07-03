<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import TipTapEditor from '@/components/editor/TipTapEditor.vue'
import AiSidebar from '@/components/editor/AiSidebar.vue'
import TagInput from '@/components/common/TagInput.vue'
import { useNoteStore } from '@/stores/noteStore'
import { formatRelative } from '@/utils/dateFormat'

const route = useRoute()
const router = useRouter()
const noteStore = useNoteStore()

const title = ref('')
const content = ref('')
const tags = ref([])
const showAi = ref(true)
const editorRef = ref(null)

const noteId = computed(() => route.params.id)
const currentNote = computed(() => noteStore.currentNote)

async function loadNote() {
  if (noteId.value) {
    await noteStore.fetchNote(noteId.value)
    if (currentNote.value) {
      title.value = currentNote.value.title || ''
      content.value = currentNote.value.content || ''
      tags.value = currentNote.value.tags || []
    }
  } else {
    noteStore.clearCurrent()
    title.value = ''
    content.value = ''
    tags.value = []
  }
}

async function save() {
  const payload = { title: title.value, content: content.value, tags: tags.value }
  if (noteId.value) {
    await noteStore.saveNote(noteId.value, payload)
  } else if (title.value || content.value) {
    const note = await noteStore.createNote(payload)
    router.replace({ name: 'note-editor', params: { id: note.id } })
  }
}

function debouncedAutoSave() {
  if (noteId.value) {
    noteStore.debouncedSave(noteId.value, {
      title: title.value,
      content: content.value,
      tags: tags.value,
    })
  }
}

watch([title, content, tags], debouncedAutoSave, { deep: true })
watch(noteId, loadNote)

onMounted(loadNote)

function handleBacklinkClick(noteTitle) {
  router.push({ name: 'search', query: { q: noteTitle } })
}

function handleInsertText(text) {
  content.value += text
}

async function createNew() {
  noteStore.clearCurrent()
  router.push({ name: 'notes' })
  title.value = ''
  content.value = ''
  tags.value = []
}
</script>

<template>
  <main class="flex h-screen flex-col bg-slate-950">
    <header class="flex items-center justify-between border-b border-slate-800 px-4 py-3">
      <nav class="flex items-center gap-4">
        <router-link to="/notes" class="text-emerald-400 hover:text-emerald-300">🌿 Garden</router-link>
        <router-link :to="{ name: 'graph' }" class="text-sm text-slate-400 hover:text-slate-200">图谱</router-link>
        <router-link :to="{ name: 'search' }" class="text-sm text-slate-400 hover:text-slate-200">搜索</router-link>
        <router-link :to="{ name: 'review' }" class="text-sm text-slate-400 hover:text-slate-200">回顾</router-link>
      </nav>
      <div class="flex items-center gap-2">
        <button type="button" class="btn-secondary text-xs" @click="createNew">新建</button>
        <button type="button" class="btn-primary text-xs" @click="save">
          {{ noteStore.saving ? '保存中…' : '保存' }}
        </button>
        <button
          type="button"
          class="btn-secondary text-xs"
          @click="showAi = !showAi"
        >
          AI
        </button>
      </div>
    </header>

    <div class="flex flex-1 overflow-hidden">
      <section class="flex flex-1 flex-col overflow-hidden p-4">
        <input
          v-model="title"
          type="text"
          class="mb-3 border-0 bg-transparent text-2xl font-bold text-slate-100 outline-none placeholder-slate-600"
          placeholder="无标题笔记"
        />
        <TagInput v-model="tags" class="mb-3" />
        <TipTapEditor
          ref="editorRef"
          v-model="content"
          class="flex-1 overflow-auto"
          @backlink-click="handleBacklinkClick"
        />
        <p v-if="currentNote?.updatedAt" class="mt-2 text-xs text-slate-500">
          上次保存 {{ formatRelative(currentNote.updatedAt) }}
        </p>
      </section>

      <AiSidebar
        v-if="showAi"
        :note-id="noteId"
        :content="content"
        @insert-text="handleInsertText"
      />
    </div>
  </main>
</template>
