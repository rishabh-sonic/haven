import { useApi } from './useApi'
import type { Author } from './usePosts'

export interface Comment {
  id: number
  body: string
  author: Author
  parentId?: number
  likeCount: number
  likedByMe: boolean
  replies: Comment[]
  createdAt: string
}

export function useComments(postId: number) {
  const { get, post } = useApi()

  async function fetchComments(): Promise<Comment[]> {
    return get<Comment[]>(`/api/posts/${postId}/comments`)
  }

  async function addComment(body: string, parentId?: number): Promise<Comment> {
    return post<Comment>(`/api/posts/${postId}/comments`, { body, parentId })
  }

  async function likeComment(commentId: number): Promise<{ liked: boolean }> {
    return post<{ liked: boolean }>(`/api/posts/${postId}/comments/${commentId}/like`)
  }

  return { fetchComments, addComment, likeComment }
}
