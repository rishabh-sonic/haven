import { useApi } from './useApi'

export interface Author {
  id: number
  username: string
  avatarUrl?: string
}

export interface Post {
  id: number
  title: string
  body: string
  author: Author
  likeCount: number
  commentCount: number
  likedByMe: boolean
  createdAt: string
  updatedAt: string
}

export interface PageResponse<T> {
  content: T[]
  totalElements: number
  totalPages: number
  last: boolean
  number: number
}

export function usePosts() {
  const { get, post, del } = useApi()

  async function fetchFeed(page = 0): Promise<PageResponse<Post>> {
    return get<PageResponse<Post>>(`/api/posts?page=${page}&size=20`)
  }

  async function fetchPost(id: number): Promise<Post> {
    return get<Post>(`/api/posts/${id}`)
  }

  async function createPost(title: string, body: string): Promise<Post> {
    return post<Post>('/api/posts', { title, body })
  }

  async function deletePost(id: number): Promise<void> {
    return del(`/api/posts/${id}`)
  }

  async function toggleLike(postId: number): Promise<{ liked: boolean }> {
    return post<{ liked: boolean }>(`/api/posts/${postId}/like`)
  }

  return { fetchFeed, fetchPost, createPost, deletePost, toggleLike }
}
