import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { apiFetch } from '../api/client'
import type { Batch, Ingredient } from '../api/types'

type IngCreate = { name: string; unit: string; description: string; aliases: string }

type BatchCreate = {
  ingredientId: string
  manufacturerLot: string
  availableQuantity: string
  expirationDate: string
}

export function IngredientsPage() {
  const qc = useQueryClient()
  const [search, setSearch] = useState('')
  const [selectedIngredient, setSelectedIngredient] = useState<string>('')

  const ingredients = useQuery({
    queryKey: ['ingredients'],
    queryFn: () => apiFetch<Ingredient[]>('/api/v1/ingredients'),
  })

  const searchQ = useQuery({
    queryKey: ['ingredients', 'search', search],
    queryFn: () => apiFetch<Ingredient[]>(`/api/v1/ingredients/search?query=${encodeURIComponent(search)}`),
    enabled: search.length >= 2,
  })

  const batches = useQuery({
    queryKey: ['batches', selectedIngredient],
    queryFn: () =>
      apiFetch<Batch[]>(`/api/v1/batches/ingredient/${selectedIngredient}/available`),
    enabled: !!selectedIngredient,
  })

  const ingForm = useForm<IngCreate>({ defaultValues: { aliases: '' } })
  const batchForm = useForm<BatchCreate>()

  const createIng = useMutation({
    mutationFn: (v: IngCreate) =>
      apiFetch<Ingredient>('/api/v1/ingredients', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          name: v.name,
          unit: v.unit || undefined,
          description: v.description || undefined,
          aliases: v.aliases
            ? v.aliases.split(',').map((s) => s.trim()).filter(Boolean)
            : [],
        }),
      }),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['ingredients'] }),
  })

  const receiveBatch = useMutation({
    mutationFn: (v: BatchCreate) =>
      apiFetch<unknown>('/api/v1/batches/receive', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          ingredientId: v.ingredientId,
          manufacturerLot: v.manufacturerLot,
          availableQuantity: Number(v.availableQuantity),
          expirationDate: v.expirationDate ? `${v.expirationDate}T12:00:00` : undefined,
        }),
      }),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['batches'] })
      batchForm.reset()
    },
  })

  const list = search.length >= 2 ? searchQ.data ?? [] : ingredients.data ?? []

  return (
    <div>
      <h1>Inventory</h1>
      <section className="section">
        <h2>Ingredients</h2>
        <input
          className="input"
          placeholder="Search (min 2 chars)…"
          value={search}
          onChange={(e) => setSearch(e.target.value)}
        />
        <table className="table">
          <thead>
            <tr>
              <th>Name</th>
              <th>Unit</th>
              <th>Batches</th>
            </tr>
          </thead>
          <tbody>
            {list.map((i) => (
              <tr key={i.id}>
                <td>{i.name}</td>
                <td>{i.unit ?? '—'}</td>
                <td>
                  <button
                    type="button"
                    className="linkish"
                    onClick={() => setSelectedIngredient(i.id)}
                  >
                    View FEFO
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </section>

      {selectedIngredient && (
        <section className="section">
          <h2>Available batches (FEFO)</h2>
          <button type="button" className="button secondary" onClick={() => setSelectedIngredient('')}>
            Clear
          </button>
          <table className="table">
            <thead>
              <tr>
                <th>Lot</th>
                <th>Qty</th>
                <th>Expires</th>
              </tr>
            </thead>
            <tbody>
              {batches.data?.map((b) => (
                <tr key={b.id}>
                  <td>{b.manufacturerLot ?? b.id}</td>
                  <td>{b.availableQuantity ?? '—'}</td>
                  <td>{b.expirationDate?.slice(0, 10) ?? '—'}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </section>
      )}

      <section className="section">
        <h2>New ingredient</h2>
        <form className="form" onSubmit={ingForm.handleSubmit((v) => createIng.mutate(v))}>
          <label>
            Name
            <input required {...ingForm.register('name')} />
          </label>
          <label>
            Unit
            <input {...ingForm.register('unit')} />
          </label>
          <label>
            Description
            <textarea rows={2} {...ingForm.register('description')} />
          </label>
          <label>
            Aliases (comma-separated)
            <input {...ingForm.register('aliases')} />
          </label>
          {createIng.error && <p className="error">{(createIng.error as Error).message}</p>}
          <button type="submit" className="button" disabled={createIng.isPending}>
            Create
          </button>
        </form>
      </section>

      <section className="section">
        <h2>Receive batch</h2>
        <form className="form" onSubmit={batchForm.handleSubmit((v) => receiveBatch.mutate(v))}>
          <label>
            Ingredient
            <select required {...batchForm.register('ingredientId')}>
              <option value="">Select…</option>
              {(ingredients.data ?? []).map((i) => (
                <option key={i.id} value={i.id}>
                  {i.name}
                </option>
              ))}
            </select>
          </label>
          <label>
            Manufacturer lot
            <input required {...batchForm.register('manufacturerLot')} />
          </label>
          <label>
            Available quantity
            <input required type="number" step="any" {...batchForm.register('availableQuantity')} />
          </label>
          <label>
            Expiration date
            <input type="date" {...batchForm.register('expirationDate')} />
          </label>
          {receiveBatch.error && <p className="error">{(receiveBatch.error as Error).message}</p>}
          <button type="submit" className="button" disabled={receiveBatch.isPending}>
            Receive
          </button>
        </form>
      </section>
    </div>
  )
}
