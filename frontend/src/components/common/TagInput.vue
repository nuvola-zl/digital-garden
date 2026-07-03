<script setup>
import { ref, watch } from 'vue'

const props = defineProps({
  modelValue: { type: Array, default: () => [] },
  placeholder: { type: String, default: '添加标签后按 Enter' },
})

const emit = defineEmits(['update:modelValue'])

const input = ref('')
const tags = ref([...props.modelValue])

watch(
  () => props.modelValue,
  (val) => {
    tags.value = [...(val || [])]
  }
)

function addTag() {
  const tag = input.value.trim().replace(/^#/, '')
  if (!tag || tags.value.includes(tag)) {
    input.value = ''
    return
  }
  tags.value.push(tag)
  input.value = ''
  emit('update:modelValue', [...tags.value])
}

function removeTag(index) {
  tags.value.splice(index, 1)
  emit('update:modelValue', [...tags.value])
}

function onKeydown(e) {
  if (e.key === 'Enter') {
    e.preventDefault()
    addTag()
  }
  if (e.key === 'Backspace' && !input.value && tags.value.length) {
    removeTag(tags.value.length - 1)
  }
}
</script>

<template>
  <section class="rounded-lg border border-slate-700 bg-slate-900 px-3 py-2">
    <ul class="flex flex-wrap gap-2">
      <li
        v-for="(tag, i) in tags"
        :key="tag"
        class="inline-flex items-center gap-1 rounded-full bg-emerald-600/20 px-2 py-1 text-xs text-emerald-400"
      >
        #{{ tag }}
        <button type="button" class="hover:text-emerald-200" @click="removeTag(i)">×</button>
      </li>
      <li class="flex-1 min-w-[120px]">
        <input
          v-model="input"
          type="text"
          class="w-full bg-transparent text-sm text-slate-200 outline-none placeholder-slate-500"
          :placeholder="placeholder"
          @keydown="onKeydown"
          @blur="addTag"
        />
      </li>
    </ul>
  </section>
</template>
