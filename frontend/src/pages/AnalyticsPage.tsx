import { useQuery } from '@tanstack/react-query'
import { useState } from 'react'
import { Link } from 'react-router-dom'
import { apiFetch } from '../api/client'
import type { ExperimentSummary, Page, RecipeSummary } from '../api/types'

export function AnalyticsPage() {
  const [recipeId, setRecipeId] = useState('')
  const [metricKey, setMetricKey] = useState('max_force_kn')
  const [limit, setLimit] = useState(5)

  const recipes = useQuery({
    queryKey: ['recipes', 'analytics-picker'],
    queryFn: () =>
      apiFetch<Page<RecipeSummary>>('/api/v1/recipes?page=0&size=200&sort=name,asc'),
  })

  const top = useQuery({
    queryKey: ['top-experiments', recipeId, metricKey, limit],
    queryFn: () =>
      apiFetch<ExperimentSummary[]>(
        `/api/v1/experiments/analytics/top?recipeId=${recipeId}&metricKey=${encodeURIComponent(metricKey)}&limit=${limit}`,
      ),
    enabled: !!recipeId,
  })

  return (
    <div>
      <h1>Top experiments</h1>
      <p className="muted">Successful runs for a recipe, sorted by a numeric key in static results JSON.</p>
      <div className="form row gap wrap">
        <label>
          Recipe
          <select value={recipeId} onChange={(e) => setRecipeId(e.target.value)}>
            <option value="">Select…</option>
            {recipes.data?.content.map((r) => (
              <option key={r.id} value={r.id}>
                {r.name}
              </option>
            ))}
          </select>
        </label>
        <label>
          Metric key
          <input value={metricKey} onChange={(e) => setMetricKey(e.target.value)} />
        </label>
        <label>
          Limit
          <input
            type="number"
            min={1}
            max={50}
            value={limit}
            onChange={(e) => setLimit(Number(e.target.value))}
          />
        </label>
      </div>
      {top.isPending && recipeId && <p>Loading…</p>}
      {top.error && <p className="error">{(top.error as Error).message}</p>}
      <table className="table">
        <thead>
          <tr>
            <th>Experiment</th>
            <th>Status</th>
          </tr>
        </thead>
        <tbody>
          {top.data?.map((e) => (
            <tr key={e.id}>
              <td>
                <Link to={`/experiments/${e.id}`}>{e.humanReadableId}</Link>
              </td>
              <td>{e.status}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}
