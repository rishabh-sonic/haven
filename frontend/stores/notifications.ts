import { defineStore } from 'pinia'
import { useAuthStore } from './auth'

export interface NotificationItem {
  id: number
  actor?: { id: number; username: string; avatarUrl?: string }
  type: string
  entityType?: string
  entityId?: number
  message: string
  read: boolean
  createdAt: string
}

export const useNotificationStore = defineStore('notifications', {
  state: () => ({
    items: [] as NotificationItem[],
    unreadCount: 0,
    page: 0,
    hasMore: true,
  }),

  actions: {
    addLive(notif: NotificationItem) {
      this.items.unshift(notif)
      if (!notif.read) this.unreadCount++
    },

    async fetchUnreadCount() {
      const config = useRuntimeConfig()
      const auth = useAuthStore()
      if (!auth.isLoggedIn) return
      try {
        const data = await $fetch<{ count: number }>(
          `${config.public.apiBase}/api/notifications/unread-count`,
          { headers: { Authorization: `Bearer ${auth.token}` } }
        )
        this.unreadCount = data.count
      } catch {
        // silently ignore
      }
    },

    async fetchPage() {
      const config = useRuntimeConfig()
      const auth = useAuthStore()
      if (!auth.isLoggedIn || !this.hasMore) return
      try {
        const data = await $fetch<{ content: NotificationItem[]; last: boolean }>(
          `${config.public.apiBase}/api/notifications?page=${this.page}&size=20`,
          { headers: { Authorization: `Bearer ${auth.token}` } }
        )
        this.items.push(...data.content)
        this.hasMore = !data.last
        this.page++
      } catch {
        // silently ignore
      }
    },

    async markAllRead() {
      const config = useRuntimeConfig()
      const auth = useAuthStore()
      if (!auth.isLoggedIn) return
      await $fetch(`${config.public.apiBase}/api/notifications/mark-read`, {
        method: 'POST',
        headers: { Authorization: `Bearer ${auth.token}` },
      })
      this.items.forEach(n => (n.read = true))
      this.unreadCount = 0
    },
  },
})
