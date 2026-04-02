export type Page<T> = {
  content: T[]
  totalElements: number
  totalPages: number
  number: number
  size: number
}

export type ExperimentSummary = {
  id: string
  humanReadableId: string
  status: string
  recipeName?: string
  executionDate?: string
  createdAt?: string
}

export type ExperimentDetail = {
  id: string
  humanReadableId: string
  recipeName?: string
  testMethodName?: string
  equipmentName?: string
  projectName?: string
  status: string
  executionDate?: string
  description?: string
  metadata?: Record<string, unknown>
  staticResults?: Record<string, unknown>
  attachments?: string[]
}

export type RecipeSummary = {
  id: string
  name: string
  status: string
}

export type RecipeDetail = RecipeSummary & {
  description?: string
  projectName?: string
  steps?: {
    id: string
    stepOrder: number
    description?: string
    ingredientName?: string
  }[]
}

export type RefOption = { id: string; name: string }

export type Ingredient = {
  id: string
  name: string
  unit?: string
  description?: string
}

export type Equipment = {
  id: string
  name: string
  description?: string
  nextCalibrationDate?: string
}

export type Batch = {
  id: string
  manufacturerLot?: string
  availableQuantity?: number
  expirationDate?: string
}

export type TelemetryPoint = {
  time: string
  metricName: string
  value: number
  eventAnnotation?: string
}
