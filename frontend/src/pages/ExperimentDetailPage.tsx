import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useParams } from 'react-router-dom'
import { useMemo, useState } from 'react'
import { useForm } from 'react-hook-form'
import {
  Line,
  LineChart,
  CartesianGrid,
  XAxis,
  YAxis,
  Tooltip,
  ResponsiveContainer,
} from 'recharts'
import { apiFetch, apiUrl } from '../api/client'
import type { ExperimentDetail, TelemetryPoint } from '../api/types'

type FinishForm = { resultsJson: string }

export function ExperimentDetailPage() {
  const { id } = useParams<{ id: string }>()
  const qc = useQueryClient()
  const [metric, setMetric] = useState<string>('')
  const [startTime, setStartTime] = useState('')
  const [endTime, setEndTime] = useState('')

  const exp = useQuery({
    queryKey: ['experiment', id],
    queryFn: () => apiFetch<ExperimentDetail>(`/api/v1/experiments/${id}`),
    enabled: !!id,
  })

  const metrics = useQuery({
    queryKey: ['telemetry-metrics', id],
    queryFn: () => apiFetch<string[]>(`/api/v1/experiments/${id}/telemetry/metric-names`),
    enabled: !!id,
  })

  const timeline = useQuery({
    queryKey: ['telemetry', id, metric, startTime, endTime],
    queryFn: () => {
      const params = new URLSearchParams()
      if (startTime) params.set('startTime', new Date(startTime).toISOString())
      if (endTime) params.set('endTime', new Date(endTime).toISOString())
      const q = params.toString()
      return apiFetch<TelemetryPoint[]>(
        `/api/v1/experiments/${id}/telemetry/metrics/${encodeURIComponent(metric)}${q ? `?${q}` : ''}`,
      )
    },
    enabled: !!id && !!metric,
  })

  const chartData = useMemo(
    () =>
      (timeline.data ?? []).map((p) => ({
        t: new Date(p.time).getTime(),
        label: new Date(p.time).toLocaleString(),
        v: p.value,
      })),
    [timeline.data],
  )

  const { register, getValues } = useForm<FinishForm>({
    defaultValues: { resultsJson: '{}' },
  })

  const startMut = useMutation({
    mutationFn: () =>
      apiFetch<void>(`/api/v1/experiments/${id}/start`, { method: 'POST' }),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['experiment', id] }),
  })

  const finishMut = useMutation({
    mutationFn: async (success: boolean) => {
      let results: Record<string, unknown>
      try {
        results = JSON.parse(getValues('resultsJson') || '{}')
      } catch {
        throw new Error('Results must be valid JSON')
      }
      const params = new URLSearchParams({ success: String(success) })
      return apiFetch<ExperimentDetail>(`/api/v1/experiments/${id}/finish?${params}`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(results),
      })
    },
    onSuccess: () => qc.invalidateQueries({ queryKey: ['experiment', id] }),
  })

  const patchAttachments = useMutation({
    mutationFn: (urls: string[]) =>
      apiFetch<ExperimentDetail>(`/api/v1/experiments/${id}/attachments`, {
        method: 'PATCH',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ attachmentUrls: urls }),
      }),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['experiment', id] }),
  })

  const uploadFile = useMutation({
    mutationFn: async (file: File) => {
      const fd = new FormData()
      fd.append('file', file)
      fd.append('experimentId', id!)
      const res = await fetch(apiUrl('/api/v1/files/upload'), {
        method: 'POST',
        body: fd,
      })
      if (!res.ok) {
        const t = await res.text()
        throw new Error(t || res.statusText)
      }
      const j = (await res.json()) as { url: string }
      return j.url
    },
    onSuccess: async (url) => {
      await patchAttachments.mutateAsync([url])
    },
  })

  if (!id) return null
  if (exp.isPending) return <p>Loading…</p>
  if (exp.error) return <p className="error">{(exp.error as Error).message}</p>
  const e = exp.data!

  return (
    <div>
      <h1>{e.humanReadableId}</h1>
      <p className="muted">
        {e.recipeName} · <span className="badge">{e.status}</span>
      </p>

      <section className="section">
        <h2>Actions</h2>
        {e.status === 'PLANNED' && (
          <button type="button" className="button" onClick={() => startMut.mutate()} disabled={startMut.isPending}>
            Start (consume inventory)
          </button>
        )}
        {e.status === 'IN_PROGRESS' && (
          <div className="form">
            <label>
              Static results (JSON)
              <textarea rows={4} {...register('resultsJson')} />
            </label>
            <div className="row gap">
              <button
                type="button"
                className="button"
                disabled={finishMut.isPending}
                onClick={() => finishMut.mutate(true)}
              >
                Finish — success
              </button>
              <button
                type="button"
                className="button secondary"
                disabled={finishMut.isPending}
                onClick={() => finishMut.mutate(false)}
              >
                Finish — failed
              </button>
            </div>
          </div>
        )}
        {(startMut.error || finishMut.error) && (
          <p className="error">{((startMut.error ?? finishMut.error) as Error).message}</p>
        )}
      </section>

      <section className="section">
        <h2>Telemetry</h2>
        <div className="row gap wrap">
          <label>
            Metric
            <select
              value={metric}
              onChange={(ev) => setMetric(ev.target.value)}
            >
              <option value="">Select…</option>
              {metrics.data?.map((m) => (
                <option key={m} value={m}>
                  {m}
                </option>
              ))}
            </select>
          </label>
          <label>
            Start (local)
            <input
              type="datetime-local"
              value={startTime}
              onChange={(ev) => setStartTime(ev.target.value)}
            />
          </label>
          <label>
            End (local)
            <input
              type="datetime-local"
              value={endTime}
              onChange={(ev) => setEndTime(ev.target.value)}
            />
          </label>
        </div>
        {timeline.isPending && metric && <p>Loading series…</p>}
        {timeline.error && <p className="error">{(timeline.error as Error).message}</p>}
        {metric && chartData.length > 0 && (
          <div className="chart-wrap">
            <ResponsiveContainer width="100%" height={280}>
              <LineChart data={chartData}>
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis
                  dataKey="t"
                  type="number"
                  domain={['dataMin', 'dataMax']}
                  tickFormatter={(ts) => new Date(ts).toLocaleTimeString()}
                />
                <YAxis dataKey="v" />
                <Tooltip
                  labelFormatter={(_, p) =>
                    p?.[0]?.payload?.label ?? ''
                  }
                />
                <Line type="monotone" dataKey="v" stroke="var(--accent)" dot={false} />
              </LineChart>
            </ResponsiveContainer>
          </div>
        )}
      </section>

      <section className="section">
        <h2>Files</h2>
        <input
          type="file"
          onChange={(ev) => {
            const f = ev.target.files?.[0]
            if (f) uploadFile.mutate(f)
            ev.target.value = ''
          }}
        />
        {uploadFile.error && <p className="error">{(uploadFile.error as Error).message}</p>}
        <ul>
          {(e.attachments ?? []).map((uri) => (
            <li key={uri}>
              <a
                href={apiUrl(`/api/v1/files/download?s3Uri=${encodeURIComponent(uri)}`)}
                target="_blank"
                rel="noreferrer"
              >
                {uri.slice(-48)}
              </a>
            </li>
          ))}
        </ul>
      </section>

      <section className="section">
        <h2>Metadata</h2>
        <pre className="code">{JSON.stringify(e.metadata ?? {}, null, 2)}</pre>
        <h3>Results</h3>
        <pre className="code">{JSON.stringify(e.staticResults ?? {}, null, 2)}</pre>
      </section>
    </div>
  )
}
