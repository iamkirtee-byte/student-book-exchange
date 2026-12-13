import { Link } from 'react-router-dom'

export function PageHeading({ eyebrow, title, description, action }) {
  return <div className="page-heading"><div><p className="eyebrow">{eyebrow}</p><h1>{title}</h1>{description && <p className="muted lead">{description}</p>}</div>{action && <div>{action}</div>}</div>
}

export function Notice({ kind = 'info', children }) {
  return children ? <div className={`notice notice-${kind}`} role={kind === 'error' ? 'alert' : 'status'}>{children}</div> : null
}

export function Loading({ label = 'Loading your books…' }) { return <div className="loading"><span className="spinner" />{label}</div> }

export function EmptyState({ title, children, action }) {
  return <div className="empty-state"><span className="empty-icon">✳</span><h3>{title}</h3><p>{children}</p>{action}</div>
}

export function BookCard({ book }) {
  return <Link className="book-card" to={`/books/${book.id}`}>
    <div className={`book-art art-${Math.abs(book.id || 0) % 5}`}><span className="art-kicker">{book.subject}</span><span className="book-spine"/><span className="art-title">{book.title}</span><span className="art-author">{book.author}</span><span className="art-stamp">M.</span></div>
    <div className="book-card-body"><div className="card-meta"><span>{book.listingType}</span><span>{book.condition?.replace('_', ' ')}</span></div><h3>{book.title}</h3><p>{book.author}</p><div className="card-foot"><span>Listed by {book.ownerName}</span><span className="arrow">↗</span></div></div>
  </Link>
}

export function BookGrid({ books }) {
  if (!books?.length) return null
  return <div className="book-grid">{books.map((book) => <BookCard key={book.id} book={book} />)}</div>
}

export function StatCard({ label, value, note, icon }) {
  return <article className="stat-card"><div className="stat-top"><span>{label}</span><span className="stat-icon">{icon}</span></div><strong>{value ?? '—'}</strong><small>{note}</small></article>
}

export function SectionTitle({ title, link, to }) {
  return <div className="section-title"><h2>{title}</h2>{link && <Link to={to}>{link} <span>↗</span></Link>}</div>
}

export function RequestStatus({ status }) {
  return <span className={`status-pill status-${status?.toLowerCase()}`}>{status?.toLowerCase()}</span>
}
