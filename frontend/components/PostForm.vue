<template>
  <div class="card p-4">
    <h3 class="font-semibold text-stone-800 mb-3">Share something</h3>
    <form @submit.prevent="handleSubmit" class="space-y-3">
      <div>
        <input v-model="title" type="text" placeholder="Title"
               class="input" :disabled="submitting" required maxlength="300"/>
      </div>
      <div>
        <textarea v-model="body" placeholder="What's on your mind?"
                  class="input resize-none" rows="4" :disabled="submitting" required></textarea>
      </div>
      <div class="flex justify-end">
        <button type="submit" class="btn-primary" :disabled="submitting || !title.trim() || !body.trim()">
          <span v-if="submitting">Posting…</span>
          <span v-else>Post</span>
        </button>
      </div>
    </form>
  </div>
</template>

<script setup lang="ts">
import { usePosts } from '~/composables/usePosts'
import type { Post } from '~/composables/usePosts'

const emit = defineEmits<{ (e: 'posted', post: Post): void }>()

const { createPost } = usePosts()
const title = ref('')
const body = ref('')
const submitting = ref(false)

async function handleSubmit() {
  if (submitting.value) return
  submitting.value = true
  try {
    const post = await createPost(title.value.trim(), body.value.trim())
    title.value = ''
    body.value = ''
    emit('posted', post)
  } finally {
    submitting.value = false
  }
}
</script>
