import { defineStore } from 'pinia'
import { ref } from 'vue'
import { noteApi } from '@/api/note'
import { debounce } from '@/utils/debounce'

export const useNoteStore = defineStore('note', () => {
  const notes = ref([])
  const currentNote = ref(null)
  const loading = ref(false)
  const saving = ref(false)

  async function fetchNotes(params = {}) {
    loading.value = true
    try {
      const data = await noteApi.list({ page: 0, size: 100, ...params })
      notes.value = data?.content || []
      return notes.value
    } finally {
      loading.value = false
    }
  }

  async function fetchNote(id) {
    loading.value = true
    try {
      currentNote.value = await noteApi.getById(id)
      return currentNote.value
    } finally {
      loading.value = false
    }
  }

  async function createNote(payload) {
    const data = await noteApi.create(payload)
    await fetchNotes()
    return data
  }

  async function saveNote(id, payload) {
    saving.value = true
    try {
      await noteApi.update(id, payload)
      currentNote.value = await noteApi.getById(id)
      await fetchNotes()
      return currentNote.value
    } finally {
      saving.value = false
    }
  }

  const debouncedSave = debounce((id, payload) => saveNote(id, payload), 800)

  async function deleteNote(id) {
    await noteApi.delete(id)
    notes.value = notes.value.filter((n) => n.id !== id)
    if (currentNote.value?.id === id) currentNote.value = null
  }

  async function semanticSearch(query, limit = 10) {
    return noteApi.semanticSearch({ query, limit })
  }

  function clearCurrent() {
    currentNote.value = null
  }

  return {
    notes,
    currentNote,
    loading,
    saving,
    fetchNotes,
    fetchNote,
    createNote,
    saveNote,
    debouncedSave,
    deleteNote,
    semanticSearch,
    clearCurrent,
  }
})
