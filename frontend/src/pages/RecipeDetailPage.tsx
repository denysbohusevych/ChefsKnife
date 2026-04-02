import { useQuery } from '@tanstack/react-query'
import { useParams, Link } from 'react-router-dom'
import { apiFetch } from '../api/client'
import type { RecipeDetail } from '../api/types'

export function RecipeDetailPage() {
  const { id } = useParams<{ id: string }>()
  const { data, error, isPending } = useQuery({
    queryKey: ['recipe', id],
    queryFn: () => apiFetch<RecipeDetail>(`/api/v1/recipes/${id}`),
    enabled: !!id,
  })

  if (!id) return null
  if (isPending) return <p>Loading…</p>
  if (error) return <p className="error">{(error as Error).message}</p>

  return (
    <div>
      <p>
        <Link to="/recipes">← Recipes</Link>
      </p>
      <h1>{data!.name}</h1>
      <p className="muted">
        <span className="badge">{data!.status}</span>
        {data!.projectName && ` · ${data!.projectName}`}
      </p>
      {data!.description && <p>{data!.description}</p>}
      <h2>Steps</h2>
      <ol>
        {(data!.steps ?? []).map((s) => (
          <li key={s.id}>
            <strong>#{s.stepOrder}</strong> {s.description ?? '—'}
            {s.ingredientName && <span className="muted"> — {s.ingredientName}</span>}
          </li>
        ))}
      </ol>
    </div>
  )
}
