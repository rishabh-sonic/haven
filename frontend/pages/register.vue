<template>
  <div class="max-w-sm mx-auto">
    <div class="card p-6 space-y-5">
      <div class="text-center">
        <h1 class="text-2xl font-bold text-stone-900">Join Haven</h1>
        <p class="text-sm text-stone-500 mt-1">Create your account</p>
      </div>

      <!-- OAuth buttons -->
      <div class="space-y-2">
        <a :href="`${apiBase}/oauth2/authorization/github`"
           class="btn w-full justify-center bg-stone-900 text-white hover:bg-stone-800">
          <svg class="w-4 h-4" fill="currentColor" viewBox="0 0 24 24">
            <path d="M12 .5C5.65.5.5 5.65.5 12c0 5.08 3.29 9.38 7.86 10.9.57.1.78-.25.78-.55v-1.93c-3.19.69-3.87-1.54-3.87-1.54-.52-1.32-1.27-1.67-1.27-1.67-1.04-.71.08-.7.08-.7 1.15.08 1.75 1.18 1.75 1.18 1.02 1.75 2.68 1.24 3.33.95.1-.74.4-1.24.72-1.52-2.55-.29-5.23-1.27-5.23-5.67 0-1.25.45-2.27 1.18-3.07-.12-.3-.51-1.45.11-3.03 0 0 .96-.31 3.15 1.18a10.95 10.95 0 0 1 5.73 0c2.19-1.49 3.15-1.18 3.15-1.18.62 1.58.23 2.73.11 3.03.74.8 1.18 1.82 1.18 3.07 0 4.41-2.69 5.38-5.25 5.66.41.36.78 1.06.78 2.13v3.16c0 .3.2.66.79.55A11.51 11.51 0 0 0 23.5 12C23.5 5.65 18.35.5 12 .5z"/>
          </svg>
          Continue with GitHub
        </a>
        <a :href="`${apiBase}/oauth2/authorization/google`"
           class="btn w-full justify-center border border-stone-200 text-stone-700 hover:bg-stone-50">
          <svg class="w-4 h-4" viewBox="0 0 24 24">
            <path fill="#4285F4" d="M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92c-.26 1.37-1.04 2.53-2.21 3.31v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.09z"/>
            <path fill="#34A853" d="M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23z"/>
            <path fill="#FBBC05" d="M5.84 14.09c-.22-.66-.35-1.36-.35-2.09s.13-1.43.35-2.09V7.07H2.18C1.43 8.55 1 10.22 1 12s.43 3.45 1.18 4.93l3.66-2.84z"/>
            <path fill="#EA4335" d="M12 5.38c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.07l3.66 2.84c.87-2.6 3.3-4.53 6.16-4.53z"/>
          </svg>
          Continue with Google
        </a>
      </div>

      <div class="flex items-center gap-3">
        <div class="flex-1 h-px bg-stone-200"/>
        <span class="text-xs text-stone-400">or</span>
        <div class="flex-1 h-px bg-stone-200"/>
      </div>

      <form @submit.prevent="handleRegister" class="space-y-3">
        <div>
          <label class="label">Username</label>
          <input v-model="username" type="text" class="input" required
                 minlength="3" maxlength="50" :disabled="loading"/>
        </div>
        <div>
          <label class="label">Email</label>
          <input v-model="email" type="email" class="input" required :disabled="loading"/>
        </div>
        <div>
          <label class="label">Password</label>
          <input v-model="password" type="password" class="input" required
                 minlength="8" :disabled="loading"/>
        </div>
        <p v-if="error" class="text-sm text-red-600">{{ error }}</p>
        <button type="submit" class="btn-primary w-full justify-center" :disabled="loading">
          {{ loading ? 'Creating account…' : 'Create account' }}
        </button>
      </form>

      <p class="text-center text-sm text-stone-500">
        Already have an account?
        <NuxtLink to="/login" class="text-indigo-600 hover:underline">Sign in</NuxtLink>
      </p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useAuthStore } from '~/stores/auth'

const config = useRuntimeConfig()
const apiBase = config.public.apiBase
const auth = useAuthStore()

if (auth.isLoggedIn) navigateTo('/')

const username = ref('')
const email = ref('')
const password = ref('')
const error = ref('')
const loading = ref(false)

async function handleRegister() {
  error.value = ''
  loading.value = true
  try {
    const data = await $fetch<{ token: string; user: any }>(`${apiBase}/api/auth/register`, {
      method: 'POST',
      body: { username: username.value, email: email.value, password: password.value },
    })
    auth.setToken(data.token)
    auth.user = data.user
    navigateTo('/')
  } catch (e: any) {
    error.value = e?.data?.message ?? 'Registration failed. Please try again.'
  } finally {
    loading.value = false
  }
}
</script>
