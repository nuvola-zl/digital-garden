<script setup>
defineProps({
  backlinks: { type: Array, default: () => [] },
})

const emit = defineEmits(['select'])
</script>

<template>
  <div class="border-t border-slate-800 px-4 py-2">
    <p class="mb-2 text-xs font-medium uppercase tracking-wide text-slate-500">
      双向链接 ({{ backlinks.length }})
    </p>
    <div class="flex flex-wrap gap-2">
      <button
        v-for="link in backlinks"
        :key="link.title"
        type="button"
        class="rounded-full bg-emerald-600/20 px-3 py-1 text-xs text-emerald-400 transition hover:bg-emerald-600/30"
        @click="emit('select', link.title)"
      >
        [[{{ link.title }}]]
      </button>
    </div>
  </div>
</template>
