<template>
  <div class="space-y-4">
    <!-- Top-level comment -->
    <div class="flex gap-3">
      <div class="w-8 h-8 rounded-full bg-indigo-100 text-indigo-700 flex items-center justify-center font-bold text-sm flex-shrink-0">
        {{ comment.author.username[0].toUpperCase() }}
      </div>
      <div class="flex-1">
        <div class="flex items-center gap-2 text-xs text-stone-500 mb-1">
          <span class="font-medium text-stone-800">{{ comment.author.username }}</span>
          <span>·</span>
          <time>{{ timeAgo(comment.createdAt) }}</time>
        </div>
        <p class="text-sm text-stone-700 leading-relaxed">{{ comment.body }}</p>
        <div class="flex items-center gap-4 mt-2">
          <button @click="handleLike"
                  :class="['flex items-center gap-1 text-xs transition-colors',
                           localLiked ? 'text-red-500' : 'text-stone-400 hover:text-red-500']">
            <svg class="w-3.5 h-3.5" fill="currentColor" viewBox="0 0 20 20">
              <path d="M3.172 5.172a4 4 0 0 1 5.656 0L10 6.343l1.172-1.171a4 4 0 1 1 5.656 5.656L10 17.657l-6.828-6.829a4 4 0 0 1 0-5.656z"/>
            </svg>
            <span>{{ localLikeCount }}</span>
          </button>
          <button @click="showReply = !showReply"
                  class="text-xs text-stone-400 hover:text-indigo-500 transition-colors">
            Reply
          </button>
        </div>

        <!-- Inline reply form -->
        <div v-if="showReply" class="mt-3">
          <CommentForm :post-id="postId" :parent-id="comment.id" compact
                       @submitted="onReplySubmitted"/>
        </div>

        <!-- Nested replies -->
        <div v-if="comment.replies?.length" class="mt-3 pl-4 border-l-2 border-stone-100 space-y-3">
          <CommentThread v-for="reply in comment.replies" :key="reply.id"
                         :comment="reply" :post-id="postId" :depth="depth + 1"/>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import type { Comment } from '~/composables/useComments'
import { useComments } from '~/composables/useComments'
import { useAuthStore } from '~/stores/auth'

const props = defineProps<{
  comment: Comment
  postId: number
  depth?: number
}>()

const emit = defineEmits<{ (e: 'reply', comment: Comment): void }>()

const auth = useAuthStore()
const { likeComment } = useComments(props.postId)
const showReply = ref(false)
const localLiked = ref(props.comment.likedByMe)
const localLikeCount = ref(props.comment.likeCount)

async function handleLike() {
  if (!auth.isLoggedIn) return navigateTo('/login')
  const result = await likeComment(props.comment.id)
  localLiked.value = result.liked
  localLikeCount.value += result.liked ? 1 : -1
}

function onReplySubmitted(reply: Comment) {
  props.comment.replies.push(reply)
  showReply.value = false
}

function timeAgo(dateStr: string): string {
  const seconds = Math.floor((Date.now() - new Date(dateStr).getTime()) / 1000)
  if (seconds < 60) return `${seconds}s ago`
  if (seconds < 3600) return `${Math.floor(seconds / 60)}m ago`
  if (seconds < 86400) return `${Math.floor(seconds / 3600)}h ago`
  return `${Math.floor(seconds / 86400)}d ago`
}
</script>
