<script setup>
import { ref, watch, onBeforeUnmount } from 'vue'
import { useEditor, EditorContent } from '@tiptap/vue-3'
import StarterKit from '@tiptap/starter-kit'
import Placeholder from '@tiptap/extension-placeholder'
import Link from '@tiptap/extension-link'
import BacklinkTooltip from './BacklinkTooltip.vue'
import { useBacklinkParser } from '@/composables/useBacklinkParser'

const props = defineProps({
  modelValue: { type: String, default: '' },
  placeholder: { type: String, default: '开始写作，使用 [[笔记标题]] 创建双向链接…' },
  editable: { type: Boolean, default: true },
})

const emit = defineEmits(['update:modelValue', 'backlink-click'])

const contentRef = ref(props.modelValue)
const { backlinks } = useBacklinkParser(contentRef)

const editor = useEditor({
  content: props.modelValue,
  editable: props.editable,
  extensions: [
    StarterKit,
    Placeholder.configure({ placeholder: props.placeholder }),
    Link.configure({ openOnClick: false }),
  ],
  editorProps: {
    attributes: {
      class:
        'prose prose-invert max-w-none min-h-[400px] focus:outline-none prose-headings:text-slate-100 prose-p:text-slate-300 prose-a:text-emerald-400',
    },
  },
  onUpdate: ({ editor: e }) => {
    const html = e.getHTML()
    contentRef.value = html
    emit('update:modelValue', html)
  },
})

watch(
  () => props.modelValue,
  (val) => {
    if (editor.value && val !== editor.value.getHTML()) {
      editor.value.commands.setContent(val, false)
    }
  }
)

watch(
  () => props.editable,
  (val) => editor.value?.setEditable(val)
)

onBeforeUnmount(() => editor.value?.destroy())

function insertBacklink(title) {
  editor.value?.chain().focus().insertContent(`[[${title}]]`).run()
}

function handleBacklinkClick(title) {
  emit('backlink-click', title)
}

defineExpose({ editor, insertBacklink })
</script>

<template>
  <div class="relative flex flex-col rounded-xl border border-slate-800 bg-slate-900/50">
    <div
      v-if="editor"
      class="flex flex-wrap gap-1 border-b border-slate-800 px-3 py-2"
    >
      <button
        type="button"
        class="rounded px-2 py-1 text-xs text-slate-400 hover:bg-slate-800 hover:text-slate-200"
        :class="{ 'bg-slate-800 text-emerald-400': editor.isActive('bold') }"
        @click="editor.chain().focus().toggleBold().run()"
      >
        B
      </button>
      <button
        type="button"
        class="rounded px-2 py-1 text-xs text-slate-400 hover:bg-slate-800 hover:text-slate-200"
        :class="{ 'bg-slate-800 text-emerald-400': editor.isActive('italic') }"
        @click="editor.chain().focus().toggleItalic().run()"
      >
        I
      </button>
      <button
        type="button"
        class="rounded px-2 py-1 text-xs text-slate-400 hover:bg-slate-800 hover:text-slate-200"
        :class="{ 'bg-slate-800 text-emerald-400': editor.isActive('heading', { level: 2 }) }"
        @click="editor.chain().focus().toggleHeading({ level: 2 }).run()"
      >
        H2
      </button>
      <button
        type="button"
        class="rounded px-2 py-1 text-xs text-slate-400 hover:bg-slate-800 hover:text-slate-200"
        @click="editor.chain().focus().toggleBulletList().run()"
      >
        列表
      </button>
      <button
        type="button"
        class="rounded px-2 py-1 text-xs text-emerald-500 hover:bg-slate-800"
        @click="insertBacklink('')"
      >
        [[链接]]
      </button>
    </div>

    <EditorContent :editor="editor" class="flex-1 px-4 py-3" />

    <BacklinkTooltip
      v-if="backlinks.length"
      :backlinks="backlinks"
      @select="handleBacklinkClick"
    />
  </div>
</template>
