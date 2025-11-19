import { useAuthStore } from '~/stores/auth'

export function useApi() {
  const config = useRuntimeConfig()
  const auth = useAuthStore()

  const authHeaders = computed(() => ({
    Authorization: auth.token ? `Bearer ${auth.token}` : '',
  }))

  async function get<T>(path: string): Promise<T> {
    return $fetch<T>(`${config.public.apiBase}${path}`, {
      headers: authHeaders.value,
    })
  }

  async function post<T>(path: string, body?: unknown): Promise<T> {
    return $fetch<T>(`${config.public.apiBase}${path}`, {
      method: 'POST',
      body,
      headers: authHeaders.value,
    })
  }

  async function del(path: string): Promise<void> {
    await $fetch(`${config.public.apiBase}${path}`, {
      method: 'DELETE',
      headers: authHeaders.value,
    })
  }

  return { get, post, del }
}
