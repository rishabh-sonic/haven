<template>
  <div class="min-h-screen">
    <AppNav />
    <main class="max-w-3xl mx-auto px-4 py-6">
      <NuxtPage />
    </main>
  </div>
</template>

<script setup lang="ts">
import { useAuthStore } from '~/stores/auth'
import { useNotificationStore } from '~/stores/notifications'
import { useWebSocket } from '~/composables/useWebSocket'

const auth = useAuthStore()
const notifs = useNotificationStore()

await auth.restore()

if (auth.isLoggedIn) {
  notifs.fetchUnreadCount()
  useWebSocket()
}
</script>
