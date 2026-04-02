import { NavLink, Outlet } from 'react-router-dom'

const linkStyle = ({ isActive }: { isActive: boolean }) => ({
  fontWeight: isActive ? 600 : 400,
  color: isActive ? 'var(--accent)' : 'var(--muted)',
})

export function AppLayout() {
  return (
    <div className="layout">
      <header className="header">
        <strong className="brand">ChefsKnife Lab</strong>
        <nav className="nav">
          <NavLink to="/" end style={linkStyle}>
            Experiments
          </NavLink>
          <NavLink to="/recipes" style={linkStyle}>
            Recipes
          </NavLink>
          <NavLink to="/ingredients" style={linkStyle}>
            Inventory
          </NavLink>
          <NavLink to="/equipment" style={linkStyle}>
            Equipment
          </NavLink>
          <NavLink to="/analytics" style={linkStyle}>
            Analytics
          </NavLink>
        </nav>
      </header>
      <main className="main">
        <Outlet />
      </main>
    </div>
  )
}
