<template>
  <div class="space-y-4">
    <div class="relative">
      <svg class="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-stone-400"
           fill="none" stroke="currentColor" viewBox="0 0 24 24">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
              d="M21 21l-4.35-4.35M17 11A6 6 0 1 1 5 11a6 6 0 0 1 12 0z"/>
      </svg>
      <input v-model="query" type="search" placeholder="Search posts…"
             class="input pl-9" @input="debouncedSearch"/>
    </div>

    <div v-if="loading" class="space-y-3">
      <div v-for="i in 3" :key="i" class="card p-4 animate-pulse h-20"/>
    </div>

    <div v-else-if="query && results.length === 0" class="text-center py-10 text-stone-400 text-sm">
      No results for "{{ query }}"
    </div>

    <div v-else class="space-y-3">
      <NuxtLink v-for="result in results" :key="result.id"
                :to="`/posts/${result.id}`"
                class="card p-4 block hover:shadow-md transition-shadow">
        <h3 class="font-semibold text-stone-900 mb-1">{{ result.title }}</h3>
        <p class="text-sm text-stone-500 line-clamp-2">{{ result.body }}</p>
        <div class="flex items-center gap-2 mt-2 text-xs text-stone-400">
          <span>by {{ result.authorUsername }}</span>
        </div>
      </NuxtLink>
    </div>
  </div>
</template>

<script setup lang="ts">
const config = useRuntimeConfig()
const query = ref('')
const results = ref<any[]>([])
const loading = ref(false)

let debounceTimer: ReturnType<typeof setTimeout>

async function doSearch() {
  if (!query.value.trim()) {
    results.value = []
    return
  }
  loading.value = true
  try {
    results.value = await $fetch<any[]>(
      `${config.public.apiBase}/api/search?q=${encodeURIComponent(query.value)}`
    )
  } finally {
    loading.value = false
  }
}

function debouncedSearch() {
  clearTimeout(debounceTimer)
  debounceTimer = setTimeout(doSearch, 350)
}

useHead({ title: 'Search — Haven' })
</script>
