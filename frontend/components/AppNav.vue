<template>
  <header class="sticky top-0 z-40 bg-white border-b border-stone-200 shadow-sm">
    <div class="max-w-3xl mx-auto px-4 h-14 flex items-center justify-between">
      <NuxtLink to="/" class="text-lg font-bold text-indigo-600 tracking-tight">Haven</NuxtLink>

      <nav class="flex items-center gap-2">
        <NuxtLink to="/search" class="btn-ghost p-2 rounded-lg" title="Search">
          <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                  d="M21 21l-4.35-4.35M17 11A6 6 0 1 1 5 11a6 6 0 0 1 12 0z"/>
          </svg>
        </NuxtLink>

        <template v-if="auth.isLoggedIn">
          <NuxtLink to="/notifications" class="btn-ghost p-2 rounded-lg relative" title="Notifications">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                    d="M15 17h5l-1.405-1.405A2.032 2.032 0 0 1 18 14.158V11a6 6 0 1 0-12 0v3.159c0 .538-.214 1.055-.595 1.436L4 17h5m6 0v1a3 3 0 1 1-6 0v-1m6 0H9"/>
            </svg>
            <span v-if="notifs.unreadCount > 0"
                  class="absolute top-1 right-1 bg-red-500 text-white text-xs rounded-full w-4 h-4 flex items-center justify-center leading-none">
              {{ notifs.unreadCount > 9 ? '9+' : notifs.unreadCount }}
            </span>
          </NuxtLink>

          <div class="relative" ref="profileRef">
            <button @click="showMenu = !showMenu" class="flex items-center gap-2 btn-ghost">
              <img v-if="auth.user?.avatarUrl" :src="auth.user.avatarUrl"
                   class="w-7 h-7 rounded-full object-cover" :alt="auth.user.username"/>
              <span v-else class="w-7 h-7 rounded-full bg-indigo-100 text-indigo-700 flex items-center justify-center text-sm font-bold">
                {{ auth.user?.username?.[0]?.toUpperCase() }}
              </span>
            </button>
            <div v-if="showMenu"
                 class="absolute right-0 mt-1 w-44 card py-1 shadow-lg">
              <p class="px-3 py-2 text-xs text-stone-500 border-b border-stone-100">
                {{ auth.user?.username }}
              </p>
              <button @click="auth.logout()" class="w-full text-left px-3 py-2 text-sm text-red-600 hover:bg-red-50">
                Sign out
              </button>
            </div>
          </div>
        </template>

        <template v-else>
          <NuxtLink to="/login" class="btn-ghost text-sm">Sign in</NuxtLink>
          <NuxtLink to="/register" class="btn-primary text-sm">Join</NuxtLink>
        </template>
      </nav>
    </div>
  </header>
</template>

<script setup lang="ts">
import { useAuthStore } from '~/stores/auth'
import { useNotificationStore } from '~/stores/notifications'

const auth = useAuthStore()
const notifs = useNotificationStore()
const showMenu = ref(false)
const profileRef = ref<HTMLElement | null>(null)

onClickOutside(profileRef, () => { showMenu.value = false })
</script>
