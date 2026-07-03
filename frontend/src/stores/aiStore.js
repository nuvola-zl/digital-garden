import { defineStore } from 'pinia'
import { ref } from 'vue'
import { aiApi } from '@/api/ai'

export const useAiStore = defineStore('ai', () => {
  const tags = ref([])
  const summary = ref('')
  const related = ref([])
  const loading = ref(false)

  async function extractTags(content) {
    loading.value = true
    try {
      tags.value = await aiApi.extractTags(content)
      return tags.value
    } finally {
      loading.value = false
    }
  }

  async function generateSummary(content) {
    loading.value = true
    try {
      summary.value = await aiApi.generateSummary(content)
      return summary.value
    } finally {
      loading.value = false
    }
  }

  async function loadRelated(noteId) {
    related.value = await aiApi.suggestRelated(noteId)
    return related.value
  }

  function reset() {
    tags.value = []
    summary.value = ''
    related.value = []
  }

  return { tags, summary, related, loading, extractTags, generateSummary, loadRelated, reset }
})
