import { Navigate, Route, Routes } from 'react-router-dom'
import { AppLayout } from './layout/AppLayout'
import { ExperimentsPage } from './pages/ExperimentsPage'
import { ExperimentDetailPage } from './pages/ExperimentDetailPage'
import { ExperimentCreatePage } from './pages/ExperimentCreatePage'
import { RecipesPage } from './pages/RecipesPage'
import { RecipeCreatePage } from './pages/RecipeCreatePage'
import { RecipeDetailPage } from './pages/RecipeDetailPage'
import { IngredientsPage } from './pages/IngredientsPage'
import { EquipmentPage } from './pages/EquipmentPage'
import { AnalyticsPage } from './pages/AnalyticsPage'
import './App.css'

export default function App() {
  return (
    <Routes>
      <Route element={<AppLayout />}>
        <Route index element={<ExperimentsPage />} />
        <Route path="experiments/new" element={<ExperimentCreatePage />} />
        <Route path="experiments/:id" element={<ExperimentDetailPage />} />
        <Route path="recipes" element={<RecipesPage />} />
        <Route path="recipes/new" element={<RecipeCreatePage />} />
        <Route path="recipes/:id" element={<RecipeDetailPage />} />
        <Route path="ingredients" element={<IngredientsPage />} />
        <Route path="equipment" element={<EquipmentPage />} />
        <Route path="analytics" element={<AnalyticsPage />} />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Route>
    </Routes>
  )
}
