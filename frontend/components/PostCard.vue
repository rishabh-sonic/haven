<template>
  <article class="card p-4 hover:shadow-md transition-shadow">
    <div class="flex items-start gap-3">
      <img v-if="post.author.avatarUrl" :src="post.author.avatarUrl"
           class="w-9 h-9 rounded-full object-cover flex-shrink-0" :alt="post.author.username"/>
      <div v-else
           class="w-9 h-9 rounded-full bg-indigo-100 text-indigo-700 flex items-center justify-center font-bold flex-shrink-0">
        {{ post.author.username[0].toUpperCase() }}
      </div>

      <div class="flex-1 min-w-0">
        <div class="flex items-center gap-2 text-xs text-stone-500 mb-1">
          <span class="font-medium text-stone-700">{{ post.author.username }}</span>
          <span>·</span>
          <time :datetime="post.createdAt">{{ timeAgo(post.createdAt) }}</time>
        </div>

        <NuxtLink :to="`/posts/${post.id}`">
          <h2 class="font-semibold text-stone-900 leading-snug hover:text-indigo-600 transition-colors">
            {{ post.title }}
          </h2>
        </NuxtLink>

        <p class="text-sm text-stone-600 mt-1 line-clamp-3">{{ post.body }}</p>

        <div class="flex items-center gap-4 mt-3">
          <button @click.prevent="handleLike"
                  :class="['flex items-center gap-1 text-sm transition-colors',
                           localLiked ? 'text-red-500' : 'text-stone-400 hover:text-red-500']">
            <svg class="w-4 h-4" fill="currentColor" viewBox="0 0 20 20">
              <path d="M3.172 5.172a4 4 0 0 1 5.656 0L10 6.343l1.172-1.171a4 4 0 1 1 5.656 5.656L10 17.657l-6.828-6.829a4 4 0 0 1 0-5.656z"/>
            </svg>
            <span>{{ localLikeCount }}</span>
          </button>

          <NuxtLink :to="`/posts/${post.id}`"
                    class="flex items-center gap-1 text-sm text-stone-400 hover:text-indigo-500 transition-colors">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                    d="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 0 1-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z"/>
            </svg>
            <span>{{ post.commentCount }}</span>
          </NuxtLink>
        </div>
      </div>
    </div>
  </article>
</template>

<script setup lang="ts">
import type { Post } from '~/composables/usePosts'
import { usePosts } from '~/composables/usePosts'
import { useAuthStore } from '~/stores/auth'

const props = defineProps<{ post: Post }>()
const emit = defineEmits<{ (e: 'liked', postId: number, liked: boolean): void }>()

const auth = useAuthStore()
const { toggleLike } = usePosts()

const localLiked = ref(props.post.likedByMe)
const localLikeCount = ref(props.post.likeCount)

async function handleLike() {
  if (!auth.isLoggedIn) return navigateTo('/login')
  const result = await toggleLike(props.post.id)
  localLiked.value = result.liked
  localLikeCount.value += result.liked ? 1 : -1
  emit('liked', props.post.id, result.liked)
}

function timeAgo(dateStr: string): string {
  const seconds = Math.floor((Date.now() - new Date(dateStr).getTime()) / 1000)
  if (seconds < 60) return `${seconds}s ago`
  if (seconds < 3600) return `${Math.floor(seconds / 60)}m ago`
  if (seconds < 86400) return `${Math.floor(seconds / 3600)}h ago`
  return `${Math.floor(seconds / 86400)}d ago`
}
</script>
