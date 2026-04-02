import { useQuery } from '@tanstack/react-query'
import { Link } from 'react-router-dom'
import { apiFetch } from '../api/client'
import type { Page, RecipeSummary } from '../api/types'

export function RecipesPage() {
  const { data, error, isPending } = useQuery({
    queryKey: ['recipes', 'all'],
    queryFn: () =>
      apiFetch<Page<RecipeSummary>>('/api/v1/recipes?page=0&size=100&sort=name,asc'),
  })

  if (isPending) return <p>Loading…</p>
  if (error) return <p className="error">{(error as Error).message}</p>

  return (
    <div>
      <div className="row space-between">
        <h1>Recipes</h1>
        <Link className="button" to="/recipes/new">
          New recipe
        </Link>
      </div>
      <table className="table">
        <thead>
          <tr>
            <th>Name</th>
            <th>Status</th>
          </tr>
        </thead>
        <tbody>
          {data?.content.map((r) => (
            <tr key={r.id}>
              <td>
                <Link to={`/recipes/${r.id}`}>{r.name}</Link>
              </td>
              <td>
                <span className="badge">{r.status}</span>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}
