import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useNavigate } from 'react-router-dom'
import { useForm } from 'react-hook-form'
import { apiFetch } from '../api/client'
import type { Page, RecipeSummary, RefOption } from '../api/types'

type FormValues = {
  recipeId: string
  testMethodId: string
  equipmentId: string
  projectId: string
  description: string
  metadataJson: string
}

export function ExperimentCreatePage() {
  const navigate = useNavigate()
  const qc = useQueryClient()
  const { register, handleSubmit } = useForm<FormValues>({
    defaultValues: { metadataJson: '{}' },
  })

  const recipes = useQuery({
    queryKey: ['recipes', 'active'],
    queryFn: () =>
      apiFetch<Page<RecipeSummary>>('/api/v1/recipes?status=ACTIVE&page=0&size=200&sort=name,asc'),
  })
  const projects = useQuery({
    queryKey: ['projects'],
    queryFn: () => apiFetch<RefOption[]>('/api/v1/projects'),
  })
  const methods = useQuery({
    queryKey: ['test-methods'],
    queryFn: () => apiFetch<RefOption[]>('/api/v1/test-methods'),
  })
  const equipment = useQuery({
    queryKey: ['equipment'],
    queryFn: () => apiFetch<unknown[]>('/api/v1/equipments'),
  })

  const create = useMutation({
    mutationFn: async (v: FormValues) => {
      let metadata: Record<string, unknown> | undefined
      try {
        metadata = v.metadataJson.trim() ? JSON.parse(v.metadataJson) : undefined
      } catch {
        throw new Error('Metadata must be valid JSON')
      }
      const body: Record<string, unknown> = {
        recipeId: v.recipeId,
        description: v.description || undefined,
        metadata,
      }
      if (v.testMethodId) body.testMethodId = v.testMethodId
      if (v.equipmentId) body.equipmentId = v.equipmentId
      if (v.projectId) body.projectId = v.projectId
      return apiFetch<{ id: string }>('/api/v1/experiments', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(body),
      })
    },
    onSuccess: (res) => {
      qc.invalidateQueries({ queryKey: ['experiments'] })
      navigate(`/experiments/${res.id}`)
    },
  })

  return (
    <div>
      <h1>New experiment</h1>
      <form
        className="form"
        onSubmit={handleSubmit((v) => create.mutate(v))}
      >
        <label>
          Recipe (ACTIVE)
          <select required {...register('recipeId')}>
            <option value="">Select…</option>
            {recipes.data?.content.map((r) => (
              <option key={r.id} value={r.id}>
                {r.name}
              </option>
            ))}
          </select>
        </label>
        <label>
          Test method
          <select {...register('testMethodId')}>
            <option value="">—</option>
            {methods.data?.map((m) => (
              <option key={m.id} value={m.id}>
                {m.name}
              </option>
            ))}
          </select>
        </label>
        <label>
          Equipment
          <select {...register('equipmentId')}>
            <option value="">—</option>
            {(equipment.data as { id: string; name: string }[] | undefined)?.map((eq) => (
              <option key={eq.id} value={eq.id}>
                {eq.name}
              </option>
            ))}
          </select>
        </label>
        <label>
          Project
          <select {...register('projectId')}>
            <option value="">—</option>
            {projects.data?.map((p) => (
              <option key={p.id} value={p.id}>
                {p.name}
              </option>
            ))}
          </select>
        </label>
        <label>
          Description
          <textarea rows={3} {...register('description')} />
        </label>
        <label>
          Metadata (JSON)
          <textarea rows={4} {...register('metadataJson')} />
        </label>
        {create.error && <p className="error">{(create.error as Error).message}</p>}
        <button type="submit" className="button" disabled={create.isPending}>
          Create
        </button>
      </form>
    </div>
  )
}
