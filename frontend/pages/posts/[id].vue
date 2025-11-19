<template>
  <div class="space-y-6">
    <NuxtLink to="/" class="inline-flex items-center gap-1 text-sm text-stone-500 hover:text-indigo-600">
      <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7"/>
      </svg>
      Back
    </NuxtLink>

    <div v-if="post" class="card p-5 space-y-3">
      <div class="flex items-center gap-2 text-xs text-stone-500">
        <span class="font-medium text-stone-700">{{ post.author.username }}</span>
        <span>·</span>
        <time>{{ timeAgo(post.createdAt) }}</time>
        <span v-if="post.author.id === auth.user?.id" class="ml-auto">
          <button @click="handleDelete" class="text-red-500 hover:text-red-700 text-xs">Delete</button>
        </span>
      </div>

      <h1 class="text-xl font-bold text-stone-900">{{ post.title }}</h1>
      <p class="text-stone-700 leading-relaxed whitespace-pre-wrap">{{ post.body }}</p>

      <div class="flex items-center gap-4 pt-2 border-t border-stone-100">
        <button @click="handleLike"
                :class="['flex items-center gap-1 text-sm transition-colors',
                         localLiked ? 'text-red-500' : 'text-stone-400 hover:text-red-500']">
          <svg class="w-4 h-4" fill="currentColor" viewBox="0 0 20 20">
            <path d="M3.172 5.172a4 4 0 0 1 5.656 0L10 6.343l1.172-1.171a4 4 0 1 1 5.656 5.656L10 17.657l-6.828-6.829a4 4 0 0 1 0-5.656z"/>
          </svg>
          <span>{{ localLikeCount }}</span>
        </button>
        <span class="text-sm text-stone-400">{{ post.commentCount }} comments</span>
      </div>
    </div>

    <!-- Comments section -->
    <div class="space-y-4">
      <h2 class="font-semibold text-stone-800">Comments</h2>

      <CommentForm v-if="auth.isLoggedIn" :post-id="postId" @submitted="onCommentAdded"/>

      <div v-if="loadingComments" class="space-y-3">
        <div v-for="i in 3" :key="i" class="h-16 bg-stone-100 rounded-xl animate-pulse"/>
      </div>

      <div v-else-if="comments.length === 0" class="text-sm text-stone-400 text-center py-6">
        No comments yet. Be the first!
      </div>

      <CommentThread v-for="comment in comments" :key="comment.id"
                     :comment="comment" :post-id="postId" :depth="0"/>
    </div>
  </div>
</template>

<script setup lang="ts">
import { usePosts } from '~/composables/usePosts'
import { useComments } from '~/composables/useComments'
import type { Comment } from '~/composables/useComments'
import { useAuthStore } from '~/stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const postId = Number(route.params.id)

const { fetchPost, toggleLike, deletePost } = usePosts()
const { fetchComments } = useComments(postId)

const post = ref<Awaited<ReturnType<typeof fetchPost>> | null>(null)
const comments = ref<Comment[]>([])
const loadingComments = ref(true)
const localLiked = ref(false)
const localLikeCount = ref(0)

onMounted(async () => {
  const [p, c] = await Promise.all([fetchPost(postId), fetchComments()])
  post.value = p
  localLiked.value = p.likedByMe
  localLikeCount.value = p.likeCount
  comments.value = c
  loadingComments.value = false
})

async function handleLike() {
  if (!auth.isLoggedIn) return navigateTo('/login')
  const result = await toggleLike(postId)
  localLiked.value = result.liked
  localLikeCount.value += result.liked ? 1 : -1
}

async function handleDelete() {
  if (!confirm('Delete this post?')) return
  await deletePost(postId)
  router.push('/')
}

function onCommentAdded(comment: Comment) {
  comments.value.push(comment)
  if (post.value) post.value.commentCount++
}

function timeAgo(dateStr: string): string {
  const seconds = Math.floor((Date.now() - new Date(dateStr).getTime()) / 1000)
  if (seconds < 60) return `${seconds}s ago`
  if (seconds < 3600) return `${Math.floor(seconds / 60)}m ago`
  if (seconds < 86400) return `${Math.floor(seconds / 3600)}h ago`
  return `${Math.floor(seconds / 86400)}d ago`
}
</script>
