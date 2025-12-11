import { Client } from '@stomp/stompjs'
import SockJS from 'sockjs-client'
import { useAuthStore } from '~/stores/auth'
import { useNotificationStore } from '~/stores/notifications'

let client: Client | null = null

export function useWebSocket() {
  const config = useRuntimeConfig()
  const auth = useAuthStore()
  const notifs = useNotificationStore()

  if (!auth.isLoggedIn || client?.connected) return

  client = new Client({
    webSocketFactory: () => new SockJS(`${config.public.wsBase}/ws`),
    connectHeaders: {
      Authorization: `Bearer ${auth.token}`,
    },
    reconnectDelay: 5000,
    onConnect: () => {
      client!.subscribe(`/user/${auth.user?.id}/queue/notifications`, (frame) => {
        try {
          const notif = JSON.parse(frame.body)
          notifs.addLive(notif)
        } catch {
          // malformed frame — ignore
        }
      })

      // Subscribe to live post feed updates
      client!.subscribe('/topic/posts', (frame) => {
        try {
          const event = JSON.parse(frame.body)
          // Page-level components react to this via provide/inject or a shared reactive
          useNuxtApp().callHook('haven:post-event', event)
        } catch {
          // ignore
        }
      })
    },
  })

  client.activate()

  onUnmounted(() => {
    client?.deactivate()
    client = null
  })
}
