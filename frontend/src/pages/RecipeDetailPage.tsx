import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useParams, Link } from 'react-router-dom'
import { apiFetch } from '../api/client'
import type { RecipeDetail } from '../api/types'

export function RecipeDetailPage() {
  const { id } = useParams<{ id: string }>()
  const qc = useQueryClient()

  const { data, error, isPending } = useQuery({
    queryKey: ['recipe', id],
    queryFn: () => apiFetch<RecipeDetail>(`/api/v1/recipes/${id}`),
    enabled: !!id,
  })

  const setStatus = useMutation({
    mutationFn: (status: string) =>
      apiFetch<void>(`/api/v1/recipes/${id}/status?status=${encodeURIComponent(status)}`, {
        method: 'PATCH',
      }),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['recipe', id] }),
  })

  if (!id) return null
  if (isPending) return <p>Loading…</p>
  if (error) return <p className="error">{(error as Error).message}</p>

  const r = data!

  return (
    <div>
      <p>
        <Link to="/recipes">← Recipes</Link>
      </p>
      <h1>{r.name}</h1>
      <p className="muted">
        <span className="badge">{r.status}</span>
        {r.projectName && ` · ${r.projectName}`}
      </p>
      {r.status === 'DRAFT' && (
        <p className="row gap wrap">
          <button
            type="button"
            className="button"
            disabled={setStatus.isPending}
            onClick={() => setStatus.mutate('ACTIVE')}
          >
            Activate (use in experiments)
          </button>
        </p>
      )}
      {r.status === 'ACTIVE' && (
        <p className="row gap wrap">
          <button
            type="button"
            className="button secondary"
            disabled={setStatus.isPending}
            onClick={() => setStatus.mutate('DRAFT')}
          >
            Set back to DRAFT
          </button>
        </p>
      )}
      {setStatus.error && <p className="error">{(setStatus.error as Error).message}</p>}
      {r.description && <p>{r.description}</p>}
      <h2>Steps</h2>
      {(r.steps ?? []).length === 0 ? (
        <p className="muted">No steps yet.</p>
      ) : (
        <ol>
          {(r.steps ?? []).map((s) => (
            <li key={s.id}>
              <strong>#{s.stepOrder}</strong> {s.description ?? '—'}
              {s.ingredientName && <span className="muted"> — {s.ingredientName}</span>}
            </li>
          ))}
        </ol>
      )}
    </div>
  )
}
