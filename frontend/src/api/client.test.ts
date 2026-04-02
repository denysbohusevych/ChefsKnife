import { describe, it, expect, vi, afterEach } from 'vitest'
import { apiFetch, ApiError } from './client'

describe('apiFetch', () => {
  afterEach(() => {
    vi.unstubAllGlobals()
  })

  it('parses JSON on success', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn().mockResolvedValue({
        ok: true,
        status: 200,
        text: async () => '{"a":1}',
      }),
    )
    await expect(apiFetch<{ a: number }>('/api/x')).resolves.toEqual({ a: 1 })
  })

  it('throws ApiError with backend message on failure', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn().mockResolvedValue({
        ok: false,
        status: 400,
        statusText: 'Bad Request',
        json: async () => ({ message: 'Invalid input' }),
        text: async () => '{"message":"Invalid input"}',
      }),
    )
    try {
      await apiFetch('/api/x')
      expect.fail('expected throw')
    } catch (e) {
      expect(e).toBeInstanceOf(ApiError)
      expect((e as ApiError).message).toBe('Invalid input')
      expect((e as ApiError).status).toBe(400)
    }
  })
})
