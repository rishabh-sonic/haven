<template>
  <div :class="['flex items-start gap-3 p-3 rounded-lg transition-colors',
                 notif.read ? 'bg-white' : 'bg-indigo-50']">
    <div class="w-8 h-8 rounded-full bg-indigo-100 text-indigo-700 flex items-center justify-center font-bold text-sm flex-shrink-0">
      {{ notif.actor?.username?.[0]?.toUpperCase() ?? '?' }}
    </div>
    <div class="flex-1 min-w-0">
      <p class="text-sm text-stone-700">{{ notif.message }}</p>
      <time class="text-xs text-stone-400 mt-0.5 block">{{ timeAgo(notif.createdAt) }}</time>
    </div>
    <div v-if="!notif.read" class="w-2 h-2 bg-indigo-500 rounded-full mt-1.5 flex-shrink-0"/>
  </div>
</template>

<script setup lang="ts">
import type { NotificationItem } from '~/stores/notifications'

defineProps<{ notif: NotificationItem }>()

function timeAgo(dateStr: string): string {
  const seconds = Math.floor((Date.now() - new Date(dateStr).getTime()) / 1000)
  if (seconds < 60) return `${seconds}s ago`
  if (seconds < 3600) return `${Math.floor(seconds / 60)}m ago`
  if (seconds < 86400) return `${Math.floor(seconds / 3600)}h ago`
  return `${Math.floor(seconds / 86400)}d ago`
}
</script>
