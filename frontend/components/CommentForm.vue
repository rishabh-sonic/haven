<template>
  <form @submit.prevent="handleSubmit" class="flex gap-2">
    <textarea v-model="body"
              :placeholder="parentId ? 'Write a reply…' : 'Add a comment…'"
              :class="['input resize-none flex-1', compact ? 'text-sm' : '']"
              :rows="compact ? 2 : 3"
              :disabled="submitting"
              required></textarea>
    <button type="submit" class="btn-primary self-end" :disabled="submitting || !body.trim()">
      <span v-if="submitting">…</span>
      <span v-else>{{ parentId ? 'Reply' : 'Comment' }}</span>
    </button>
  </form>
</template>

<script setup lang="ts">
import { useComments } from '~/composables/useComments'
import type { Comment } from '~/composables/useComments'

const props = defineProps<{
  postId: number
  parentId?: number
  compact?: boolean
}>()

const emit = defineEmits<{ (e: 'submitted', comment: Comment): void }>()

const { addComment } = useComments(props.postId)
const body = ref('')
const submitting = ref(false)

async function handleSubmit() {
  if (submitting.value || !body.value.trim()) return
  submitting.value = true
  try {
    const comment = await addComment(body.value.trim(), props.parentId)
    body.value = ''
    emit('submitted', comment)
  } finally {
    submitting.value = false
  }
}
</script>
