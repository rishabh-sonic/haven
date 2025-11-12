<template>
  <div class="flex items-center justify-center min-h-[40vh]">
    <div class="text-center space-y-2">
      <div class="w-8 h-8 border-2 border-indigo-600 border-t-transparent rounded-full animate-spin mx-auto"/>
      <p class="text-stone-500 text-sm">Signing you in…</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useAuthStore } from '~/stores/auth'

const route = useRoute()
const auth = useAuthStore()

onMounted(async () => {
  const token = route.query.token as string
  if (!token) return navigateTo('/login')
  auth.setToken(token)
  await auth.fetchMe()
  navigateTo('/')
})
</script>
