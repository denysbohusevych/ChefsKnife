import { useQuery } from '@tanstack/react-query'
import { Link } from 'react-router-dom'
import { apiFetch } from '../api/client'
import type { ExperimentSummary, Page } from '../api/types'

export function ExperimentsPage() {
  const { data, error, isPending } = useQuery({
    queryKey: ['experiments', 0],
    queryFn: () => apiFetch<Page<ExperimentSummary>>('/api/v1/experiments?page=0&size=50&sort=createdAt,desc'),
  })

  if (isPending) return <p>Loading…</p>
  if (error) return <p className="error">{(error as Error).message}</p>

  return (
    <div>
      <div className="row space-between">
        <h1>Experiments</h1>
        <Link className="button" to="/experiments/new">
          New experiment
        </Link>
      </div>
      <table className="table">
        <thead>
          <tr>
            <th>ID</th>
            <th>Recipe</th>
            <th>Status</th>
            <th>Created</th>
          </tr>
        </thead>
        <tbody>
          {data?.content.map((e) => (
            <tr key={e.id}>
              <td>
                <Link to={`/experiments/${e.id}`}>{e.humanReadableId}</Link>
              </td>
              <td>{e.recipeName ?? '—'}</td>
              <td>
                <span className="badge">{e.status}</span>
              </td>
              <td>{e.createdAt?.replace('T', ' ').slice(0, 19) ?? '—'}</td>
            </tr>
          ))}
        </tbody>
      </table>
      {data?.content.length === 0 && <p>No experiments yet.</p>}
    </div>
  )
}
