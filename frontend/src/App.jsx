import { Link, Navigate, Outlet, Route, Routes, useLocation } from 'react-router-dom'
import { useAuth } from './AuthContext'
import { HomePage, LoginPage, RegisterPage, ExplorePage, BookDetailPage,
  DashboardPage, ListingsPage, BookFormPage, RequestsPage, NotificationsPage, AdminPage } from './pages'
import { Loading } from './components'

function SiteLayout() {
  const { user, logout } = useAuth()
  const location = useLocation()
  return <>
    <header className="topbar">
      <Link className="brand" to="/"><span className="brand-mark">m</span> margin<span className="brand-dot">.</span></Link>
      <nav className="main-nav">
        <Link className={location.pathname === '/explore' ? 'active' : ''} to="/explore">Explore books</Link>
        {user && <Link to="/app/requests">Requests</Link>}
        {user && <Link to="/app/notifications">Notifications</Link>}
        {user?.role === 'ADMIN' && <Link to="/app/admin">Admin</Link>}
      </nav>
      <div className="nav-actions">
        {user ? <>
          <Link className="avatar-link" to="/app">{user.name?.slice(0, 1).toUpperCase()}</Link>
          <button className="text-button" onClick={logout}>Log out</button>
        </> : <>
          <Link className="text-button login-link" to="/login">Log in</Link>
          <Link className="button button-dark button-small" to="/register">Join the exchange <span>↗</span></Link>
        </>}
      </div>
    </header>
    <main><Outlet /></main>
    <footer className="footer"><Link className="brand" to="/"><span className="brand-mark">m</span> margin<span className="brand-dot">.</span></Link><span>Good books should keep moving.</span><span>Built for students, shared with care.</span></footer>
  </>
}

function ProtectedRoute() {
  const { user, ready } = useAuth()
  const location = useLocation()
  if (!ready) return <div className="route-loading"><Loading label="Checking your account…"/></div>
  return user ? <Outlet /> : <Navigate to="/login" replace state={{ from: location.pathname }} />
}

function AdminRoute() {
  const { user } = useAuth()
  return user?.role === 'ADMIN' ? <AdminPage /> : <Navigate to="/app" replace />
}

export default function App() {
  return <Routes>
    <Route element={<SiteLayout />}>
      <Route index element={<HomePage />} />
      <Route path="explore" element={<ExplorePage />} />
      <Route path="books/:id" element={<BookDetailPage />} />
      <Route path="login" element={<LoginPage />} />
      <Route path="register" element={<RegisterPage />} />
      <Route element={<ProtectedRoute />}>
        <Route path="app" element={<DashboardPage />} />
        <Route path="app/listings" element={<ListingsPage />} />
        <Route path="app/listings/new" element={<BookFormPage />} />
        <Route path="app/listings/:id/edit" element={<BookFormPage />} />
        <Route path="app/requests" element={<RequestsPage />} />
        <Route path="app/notifications" element={<NotificationsPage />} />
        <Route path="app/admin" element={<AdminRoute />} />
      </Route>
      <Route path="*" element={<HomePage />} />
    </Route>
  </Routes>
}
