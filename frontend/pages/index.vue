<template>
  <div class="space-y-4">
    <!-- Post composer (logged-in users only) -->
    <PostForm v-if="auth.isLoggedIn" @posted="onNewPost"/>

    <!-- Feed -->
    <div v-if="pending" class="space-y-3">
      <div v-for="i in 5" :key="i" class="card p-4 animate-pulse">
        <div class="h-4 bg-stone-100 rounded w-1/3 mb-2"/>
        <div class="h-3 bg-stone-100 rounded w-full mb-1"/>
        <div class="h-3 bg-stone-100 rounded w-2/3"/>
      </div>
    </div>

    <template v-else>
      <TransitionGroup name="feed" tag="div" class="space-y-3">
        <PostCard v-for="post in posts" :key="post.id" :post="post"/>
      </TransitionGroup>

      <div v-if="!hasMore" class="text-center text-sm text-stone-400 py-4">
        You've reached the end
      </div>
      <button v-else @click="loadMore" class="w-full btn-ghost py-3"
              :disabled="loadingMore">
        {{ loadingMore ? 'Loading…' : 'Load more' }}
      </button>
    </template>
  </div>
</template>

<script setup lang="ts">
import { usePosts } from '~/composables/usePosts'
import type { Post } from '~/composables/usePosts'
import { useAuthStore } from '~/stores/auth'

const auth = useAuthStore()
const { fetchFeed } = usePosts()

const posts = ref<Post[]>([])
const page = ref(0)
const hasMore = ref(true)
const pending = ref(true)
const loadingMore = ref(false)

async function loadPage(p: number) {
  const data = await fetchFeed(p)
  posts.value.push(...data.content)
  hasMore.value = !data.last
  page.value = p + 1
}

async function loadMore() {
  loadingMore.value = true
  try { await loadPage(page.value) }
  finally { loadingMore.value = false }
}

function onNewPost(post: Post) {
  posts.value.unshift(post)
}

onMounted(async () => {
  try { await loadPage(0) }
  finally { pending.value = false }
})
</script>

<style scoped>
.feed-enter-active { transition: all 0.3s ease; }
.feed-enter-from  { opacity: 0; transform: translateY(-8px); }
</style>
