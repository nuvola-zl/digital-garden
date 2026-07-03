import { ref, onUnmounted, watch } from 'vue'
import { useAuthStore } from '@/stores/authStore'
import { WS_EVENTS } from '@/utils/constants'

const WS_BASE = 'ws://localhost:8080/ws'

export function useWebSocket(options = {}) {
  const authStore = useAuthStore()
  const socket = ref(null)
  const connected = ref(false)
  const lastMessage = ref(null)
  const reconnectAttempts = ref(0)

  const maxReconnect = options.maxReconnect ?? 5
  const reconnectDelay = options.reconnectDelay ?? 3000
  const handlers = new Map()

  let reconnectTimer = null

  function connect() {
    if (!authStore.token) return
    if (socket.value?.readyState === WebSocket.OPEN) return

    disconnect()

    const url = `${WS_BASE}?token=${encodeURIComponent(authStore.token)}`
    const ws = new WebSocket(url)

    ws.onopen = () => {
      connected.value = true
      reconnectAttempts.value = 0
      options.onConnect?.()
    }

    ws.onmessage = (event) => {
      try {
        const data = JSON.parse(event.data)
        lastMessage.value = data
        const type = data.type || data.event
        handlers.get(type)?.forEach((fn) => fn(data.payload || data))
        options.onMessage?.(data)
      } catch {
        lastMessage.value = { raw: event.data }
      }
    }

    ws.onclose = () => {
      connected.value = false
      socket.value = null
      options.onDisconnect?.()
      scheduleReconnect()
    }

    ws.onerror = (err) => {
      options.onError?.(err)
    }

    socket.value = ws
  }

  function disconnect() {
    clearTimeout(reconnectTimer)
    if (socket.value) {
      socket.value.onclose = null
      socket.value.close()
      socket.value = null
    }
    connected.value = false
  }

  function scheduleReconnect() {
    if (reconnectAttempts.value >= maxReconnect) return
    reconnectAttempts.value += 1
    reconnectTimer = setTimeout(connect, reconnectDelay)
  }

  function send(type, payload) {
    if (socket.value?.readyState !== WebSocket.OPEN) return false
    socket.value.send(JSON.stringify({ type, payload }))
    return true
  }

  function on(event, handler) {
    if (!handlers.has(event)) handlers.set(event, new Set())
    handlers.get(event).add(handler)
    return () => handlers.get(event)?.delete(handler)
  }

  watch(
    () => authStore.token,
    (token) => {
      if (token) connect()
      else disconnect()
    },
    { immediate: true }
  )

  onUnmounted(disconnect)

  return {
    socket,
    connected,
    lastMessage,
    connect,
    disconnect,
    send,
    on,
    WS_EVENTS,
  }
}
