import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { apiFetch } from '../api/client'
import type { Equipment } from '../api/types'

type EqCreate = { name: string; description: string; nextCalibrationDate: string }

export function EquipmentPage() {
  const qc = useQueryClient()
  const [warningDays, setWarningDays] = useState(14)

  const all = useQuery({
    queryKey: ['equipment'],
    queryFn: () => apiFetch<Equipment[]>('/api/v1/equipments'),
  })

  const alerts = useQuery({
    queryKey: ['equipment', 'alerts', warningDays],
    queryFn: () =>
      apiFetch<Equipment[]>(`/api/v1/equipments/calibration-alerts?warningDays=${warningDays}`),
  })

  const form = useForm<EqCreate>()

  const create = useMutation({
    mutationFn: (v: EqCreate) =>
      apiFetch<Equipment>('/api/v1/equipments', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          name: v.name,
          description: v.description || undefined,
          nextCalibrationDate: v.nextCalibrationDate
            ? `${v.nextCalibrationDate}T12:00:00`
            : undefined,
        }),
      }),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['equipment'] }),
  })

  return (
    <div>
      <h1>Equipment</h1>
      <section className="section">
        <h2>Calibration alerts</h2>
        <label>
          Warning window (days)
          <input
            type="number"
            min={1}
            max={365}
            value={warningDays}
            onChange={(e) => setWarningDays(Number(e.target.value))}
          />
        </label>
        <table className="table">
          <thead>
            <tr>
              <th>Name</th>
              <th>Next calibration</th>
            </tr>
          </thead>
          <tbody>
            {alerts.data?.map((eq) => (
              <tr key={eq.id}>
                <td>{eq.name}</td>
                <td>{eq.nextCalibrationDate?.replace('T', ' ').slice(0, 16) ?? '—'}</td>
              </tr>
            ))}
          </tbody>
        </table>
        {alerts.data?.length === 0 && <p className="muted">No upcoming calibrations.</p>}
      </section>

      <section className="section">
        <h2>All equipment</h2>
        <table className="table">
          <thead>
            <tr>
              <th>Name</th>
              <th>Next calibration</th>
            </tr>
          </thead>
          <tbody>
            {all.data?.map((eq) => (
              <tr key={eq.id}>
                <td>{eq.name}</td>
                <td>{eq.nextCalibrationDate?.replace('T', ' ').slice(0, 16) ?? '—'}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </section>

      <section className="section">
        <h2>Register equipment</h2>
        <form className="form" onSubmit={form.handleSubmit((v) => create.mutate(v))}>
          <label>
            Name
            <input required {...form.register('name')} />
          </label>
          <label>
            Description
            <textarea rows={2} {...form.register('description')} />
          </label>
          <label>
            Next calibration (date)
            <input type="date" {...form.register('nextCalibrationDate')} />
          </label>
          {create.error && <p className="error">{(create.error as Error).message}</p>}
          <button type="submit" className="button" disabled={create.isPending}>
            Create
          </button>
        </form>
      </section>
    </div>
  )
}
