import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { Link, useNavigate } from 'react-router-dom'
import { useForm, useFieldArray } from 'react-hook-form'
import { apiFetch } from '../api/client'
import type { Ingredient, RefOption } from '../api/types'

const ACTION_TYPES = [
  'ADD_INGREDIENT',
  'HEAT',
  'MIX',
  'WAIT',
  'MOUNT_SAMPLE',
  'APPLY_FORCE',
  'RECORD_DATA',
] as const

type StepForm = {
  stepOrder: number
  actionType: string
  ingredientId: string
  description: string
}

type FormValues = {
  name: string
  description: string
  projectId: string
  tagsCsv: string
  steps: StepForm[]
}

export function RecipeCreatePage() {
  const navigate = useNavigate()
  const qc = useQueryClient()

  const projects = useQuery({
    queryKey: ['projects'],
    queryFn: () => apiFetch<RefOption[]>('/api/v1/projects'),
  })

  const ingredients = useQuery({
    queryKey: ['ingredients'],
    queryFn: () => apiFetch<Ingredient[]>('/api/v1/ingredients'),
  })

  const { register, control, handleSubmit } = useForm<FormValues>({
    defaultValues: {
      name: '',
      description: '',
      projectId: '',
      tagsCsv: '',
      steps: [
        {
          stepOrder: 1,
          actionType: 'MIX',
          ingredientId: '',
          description: '',
        },
      ],
    },
  })

  const { fields, append, remove } = useFieldArray({ control, name: 'steps' })

  const create = useMutation({
    mutationFn: async (v: FormValues) => {
      const tags = v.tagsCsv
        .split(',')
        .map((s) => s.trim())
        .filter(Boolean)
      const steps = v.steps.map((s) => ({
        stepOrder: s.stepOrder,
        actionType: s.actionType,
        ingredientId: s.ingredientId || undefined,
        description: s.description || undefined,
        actionParameters: {} as Record<string, unknown>,
      }))
      const body: Record<string, unknown> = {
        name: v.name.trim(),
        description: v.description.trim() || undefined,
        tags: tags.length ? tags : undefined,
        steps,
      }
      if (v.projectId) body.projectId = v.projectId
      return apiFetch<{ id: string }>('/api/v1/recipes', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(body),
      })
    },
    onSuccess: (res) => {
      qc.invalidateQueries({ queryKey: ['recipes'] })
      navigate(`/recipes/${res.id}`)
    },
  })

  return (
    <div>
      <p>
        <Link to="/recipes">← Recipes</Link>
      </p>
      <h1>New recipe</h1>
      <p className="muted">
        New recipes are saved as <span className="badge">DRAFT</span>. Activate them on the recipe page before
        starting experiments.
      </p>

      <form className="form wide" onSubmit={handleSubmit((v) => create.mutate(v))}>
        <label>
          Name *
          <input required {...register('name')} />
        </label>
        <label>
          Description
          <textarea rows={3} {...register('description')} />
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
          Tags (comma-separated)
          <input {...register('tagsCsv')} placeholder="e.g. high-temp, qa" />
        </label>

        <div className="section">
          <div className="row space-between">
            <h2 style={{ margin: 0 }}>Steps</h2>
            <button
              type="button"
              className="button secondary"
              onClick={() =>
                append({
                  stepOrder: fields.length + 1,
                  actionType: 'WAIT',
                  ingredientId: '',
                  description: '',
                })
              }
            >
              Add step
            </button>
          </div>
          <p className="muted small">
            Leave steps empty by removing all rows, or add at least one step. Ingredient is optional (e.g. for HEAT /
            WAIT).
          </p>

          {fields.map((field, index) => (
            <div key={field.id} className="step-card">
              <div className="row space-between">
                <strong>Step {index + 1}</strong>
                <button type="button" className="linkish" onClick={() => remove(index)}>
                  Remove
                </button>
              </div>
              <label>
                Order
                <input
                  type="number"
                  min={1}
                  {...register(`steps.${index}.stepOrder`, { valueAsNumber: true })}
                />
              </label>
              <label>
                Action
                <select {...register(`steps.${index}.actionType`)}>
                  {ACTION_TYPES.map((a) => (
                    <option key={a} value={a}>
                      {a}
                    </option>
                  ))}
                </select>
              </label>
              <label>
                Ingredient
                <select {...register(`steps.${index}.ingredientId`)}>
                  <option value="">—</option>
                  {(ingredients.data ?? []).map((i) => (
                    <option key={i.id} value={i.id}>
                      {i.name}
                    </option>
                  ))}
                </select>
              </label>
              <label>
                Step description
                <textarea rows={2} {...register(`steps.${index}.description`)} />
              </label>
            </div>
          ))}
        </div>

        {create.error && <p className="error">{(create.error as Error).message}</p>}
        <button type="submit" className="button" disabled={create.isPending}>
          Create recipe
        </button>
      </form>
    </div>
  )
}
