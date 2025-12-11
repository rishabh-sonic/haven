<template>
  <div class="space-y-4">
    <div class="flex items-center justify-between">
      <h1 class="text-lg font-bold text-stone-900">Notifications</h1>
      <button v-if="notifs.unreadCount > 0"
              @click="notifs.markAllRead()"
              class="text-sm text-indigo-600 hover:underline">
        Mark all read
      </button>
    </div>

    <div v-if="!auth.isLoggedIn" class="card p-6 text-center text-stone-500 text-sm">
      <NuxtLink to="/login" class="text-indigo-600 hover:underline">Sign in</NuxtLink> to see notifications
    </div>

    <div v-else>
      <div v-if="loading" class="space-y-2">
        <div v-for="i in 5" :key="i" class="h-14 bg-stone-100 rounded-xl animate-pulse"/>
      </div>

      <div v-else-if="notifs.items.length === 0" class="text-center py-12 text-stone-400 text-sm">
        No notifications yet
      </div>

      <div v-else class="space-y-1">
        <NotificationItem v-for="n in notifs.items" :key="n.id" :notif="n"/>
        <button v-if="notifs.hasMore" @click="notifs.fetchPage()"
                class="w-full btn-ghost py-2 text-sm mt-2">
          Load more
        </button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useAuthStore } from '~/stores/auth'
import { useNotificationStore } from '~/stores/notifications'

const auth = useAuthStore()
const notifs = useNotificationStore()
const loading = ref(false)

onMounted(async () => {
  if (!auth.isLoggedIn) return
  if (notifs.items.length === 0) {
    loading.value = true
    await notifs.fetchPage()
    loading.value = false
  }
})

useHead({ title: 'Notifications — Haven' })
</script>
