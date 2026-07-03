import { ref, onUnmounted } from 'vue'
import { getAiStreamUrl } from '@/api/ai'
import { useAuthStore } from '@/stores/authStore'
import { useAiStore } from '@/stores/aiStore'

export function useAiStream() {
  const aiStore = useAiStore()
  const abortController = ref(null)
  const error = ref(null)

  async function streamChat(payload, { onChunk, onDone, onError } = {}) {
    stop()
    error.value = null
    aiStore.resetStream()
    aiStore.streaming = true

    const authStore = useAuthStore()
    abortController.value = new AbortController()

    try {
      const response = await fetch(getAiStreamUrl(), {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          Authorization: authStore.token ? `Bearer ${authStore.token}` : '',
        },
        body: JSON.stringify(payload),
        signal: abortController.value.signal,
      })

      if (!response.ok) {
        throw new Error(`Stream failed: ${response.status}`)
      }

      const reader = response.body?.getReader()
      if (!reader) throw new Error('No response body')

      const decoder = new TextDecoder()
      let buffer = ''

      while (true) {
        const { done, value } = await reader.read()
        if (done) break

        buffer += decoder.decode(value, { stream: true })
        const lines = buffer.split('\n')
        buffer = lines.pop() || ''

        for (const line of lines) {
          const trimmed = line.trim()
          if (!trimmed || trimmed === 'data: [DONE]') continue

          let chunk = trimmed
          if (trimmed.startsWith('data: ')) {
            chunk = trimmed.slice(6)
          }

          try {
            const parsed = JSON.parse(chunk)
            const text = parsed.content || parsed.delta || parsed.text || ''
            if (text) {
              aiStore.appendStreamChunk(text)
              onChunk?.(text)
            }
          } catch {
            aiStore.appendStreamChunk(chunk)
            onChunk?.(chunk)
          }
        }
      }

      if (aiStore.streamContent) {
        aiStore.addMessage('assistant', aiStore.streamContent)
      }
      onDone?.(aiStore.streamContent)
    } catch (err) {
      if (err.name !== 'AbortError') {
        error.value = err.message || 'Stream error'
        onError?.(err)
      }
    } finally {
      aiStore.streaming = false
      abortController.value = null
    }
  }

  function stop() {
    abortController.value?.abort()
    abortController.value = null
    aiStore.streaming = false
  }

  onUnmounted(stop)

  return {
    error,
    streamChat,
    stop,
  }
}
